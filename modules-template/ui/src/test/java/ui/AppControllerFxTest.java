/**
 * AI: Claude Sonnet 3.5 used for test generation.
 * Quality control: Code reviewed and tests verified to pass.
 */
package ui;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;

public class AppControllerFxTest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        // Launch JavaFX Application class
        new App().start(stage);
    }

    @Test
    void testAppStartsAndShowsWindow() {
        WaitForAsyncUtils.waitForFxEvents();
        boolean anyShowing = Window.getWindows().stream().anyMatch(Window::isShowing);
        assertTrue(anyShowing, "Expected at least one JavaFX window to be showing");
    }

    @Test
    void testNavigationToNewPoolPane() {
        // Click "New Pool" entry point
        clickOn("#new_pool_main");
        WaitForAsyncUtils.waitForFxEvents();

        AnchorPane main = lookup("#main_screen").query();
        AnchorPane newPane = lookup("#new_pool_pane").query();
        AnchorPane active = lookup("#active_pools_pane").query();

        assertFalse(main.isVisible(), "Main screen should be hidden");
        assertTrue(newPane.isVisible(), "New pool pane should be visible");
        assertFalse(active.isVisible(), "Active pools pane should be hidden");

        assertFalse(newPane.isDisable(), "New pool pane should be enabled");
    }

    @Test
    void testAddParticipantUpdatesUI() {
        clickOn("#new_pool_main");

        // Add single participant "Alice"
        clickOn("#participantNameField").write("Alice");
        clickOn("#addParticipantButton");
        WaitForAsyncUtils.waitForFxEvents();

        // Check participantsList has label "Alice"
        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        boolean found = participantsList.getChildren().stream()
                .flatMap(n -> {
                    if (n instanceof VBox v) return v.getChildren().stream();
                    if (n instanceof javafx.scene.layout.HBox h) return h.getChildren().stream();
                    return java.util.stream.Stream.of(n);
                })
                .filter(n -> n instanceof Label)
                .map(n -> ((Label) n).getText())
                .anyMatch("Alice"::equals);
        assertTrue(found, "Expected to find 'Alice' in participants list");

        // Check paidByComboBox contains "Alice"
        ComboBox<String> paidBy = lookup("#paidByComboBox").queryComboBox();
        assertTrue(paidBy.getItems().contains("Alice"), "paidByComboBox should contain 'Alice'");
    }

    @Test
    void testCreatePoolClearsForm() {
        clickOn("#new_pool_main");

        // Fill pool name
        clickOn("#poolNameField").write("Trip Pool");

        // Add participant
        clickOn("#participantNameField").write("Alice");
        clickOn("#addParticipantButton");

        // Add expense paid by Alice
        clickOn("#expenseNameField").write("Food");
        clickOn("#expenseAmountField").write("100");
        ComboBox<String> paidBy = lookup("#paidByComboBox").queryComboBox();
        interact(() -> paidBy.getSelectionModel().select("Alice"));
        clickOn("#addExpenseButton");

        // Create pool → controller should save + clean()
        clickOn("#createPoolButton");
        WaitForAsyncUtils.waitForFxEvents();

        // Assert form cleared
        assertEquals("", text("#poolNameField"), "poolNameField should be cleared");
        assertEquals("", text("#participantNameField"), "participantNameField should be cleared");
        assertEquals("", text("#expenseNameField"), "expenseNameField should be cleared");
        assertEquals("", text("#expenseAmountField"), "expenseAmountField should be cleared");

        ComboBox<String> paidByAfter = lookup("#paidByComboBox").queryComboBox();
        assertTrue(paidByAfter.getItems().isEmpty(), "paidByComboBox items should be cleared");

        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        VBox expensesList = lookup("#expensesList").queryAs(VBox.class);
        assertTrue(participantsList.getChildren().isEmpty(), "participantsList should be cleared");
        assertTrue(expensesList.getChildren().isEmpty(), "expensesList should be cleared");
    }

    // --- small helper ---
    private String text(String selector) {
        Node n = lookup(selector).query();
        if (n instanceof TextField tf) return tf.getText();
        throw new IllegalArgumentException("Not a TextField: " + selector);
    }
}
