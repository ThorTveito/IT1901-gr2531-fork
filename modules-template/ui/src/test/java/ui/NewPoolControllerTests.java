package ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NewPoolControllerTests {

    private NewPoolController controller;
    private TextField poolNameField;
    private TextField participantNameField;
    private VBox participantsList;
    private boolean navigated;

    @BeforeAll
    static void initFx() throws Exception {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX startup timeout");
        } catch (IllegalStateException already) {
            // toolkit already running – ok
        }
    }

    @BeforeEach
    void setup() {
        controller = new NewPoolController();
        poolNameField = new TextField();
        participantNameField = new TextField();
        participantsList = new VBox();
        navigated = false;

        controller.initialize(
                poolNameField,
                participantNameField,
                participantsList,
                () -> navigated = true
        );
    }

    @Test
    void addParticipantAddsRowAndClearsField() throws Exception {
        runOnFxThread(() -> participantNameField.setText("Alice"));
        runOnFxThread(controller::handleAddParticipant);

        assertEquals(1, participantsList.getChildren().size(), "one participant row expected");
        assertEquals("", participantNameField.getText(), "participant field cleared");
    }

    @Test
    void removeParticipantButtonRemovesRow() throws Exception {
        runOnFxThread(() -> participantNameField.setText("Bob"));
        runOnFxThread(controller::handleAddParticipant);
        assertEquals(1, participantsList.getChildren().size());

        runOnFxThread(() -> {
            var row = participantsList.getChildren().get(0);
            Button remove = (Button) ((javafx.scene.layout.HBox) row).getChildren().get(1);
            remove.fire();
        });

        assertTrue(participantsList.getChildren().isEmpty(), "row should be removed");
    }

    @Test
    void createPoolValidationPreventsNavigationOnInvalid() throws Exception {
        // No name, no participants
        runOnFxThread(controller::handleCreatePool);
        assertFalse(navigated, "should not navigate on invalid form");

        // Name but no participants
        runOnFxThread(() -> poolNameField.setText("Trip"));
        runOnFxThread(controller::handleCreatePool);
        assertFalse(navigated, "should not navigate without participants");

        // Participant but no name
        runOnFxThread(() -> participantNameField.setText("Alice"));
        runOnFxThread(controller::handleAddParticipant);
        runOnFxThread(() -> poolNameField.setText(""));
        runOnFxThread(controller::handleCreatePool);
        assertFalse(navigated, "should not navigate without name");
    }

    @Test
    void createPoolNavigatesAndCleansForm() throws Exception {
        runOnFxThread(() -> poolNameField.setText("Trip"));
        runOnFxThread(() -> participantNameField.setText("Alice"));
        runOnFxThread(controller::handleAddParticipant);

        runOnFxThread(controller::handleCreatePool);

        assertTrue(navigated, "expected navigation after creating pool");
        assertEquals("", poolNameField.getText());
        assertTrue(participantsList.getChildren().isEmpty());
    }

    @Test
    void backButtonCleansAndNavigates() throws Exception {
        runOnFxThread(() -> participantNameField.setText("Alice"));
        runOnFxThread(controller::handleAddParticipant);
        runOnFxThread(controller::handleBackButton);

        assertTrue(navigated, "should navigate back");
        assertTrue(participantsList.getChildren().isEmpty(), "should clear list");
    }

    private void runOnFxThread(Runnable r) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> { try { r.run(); } finally { latch.countDown(); } });
        if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX action timeout");
    }
}
