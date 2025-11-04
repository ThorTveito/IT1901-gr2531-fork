package ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * Basic smoke tests for the Pool History view.
 */
public class PoolHistoryControllerTest extends ApplicationTest {

    private PoolHistoryController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass()
        .getResource("/ui/views/PoolHistoryView.fxml"));

        Parent root = loader.load();
        controller = loader.getController();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();

        // Initialize NavigationService (it will reuse the existing scene)
        NavigationService navigationService = NavigationService.getInstance();
        navigationService.initialize(stage);
        controller.setNavigationService(navigationService);
    }

    @BeforeEach
    void setUp() {
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
    }

    @Test
    void testUiComponentsExist() {
        // Back button
        Button backButton = lookup("Back").queryAs(Button.class);
        assertNotNull(backButton, "Back button should exist");
        assertTrue(backButton.isVisible(), "Back button should be visible");

        // History scroll pane container
        ScrollPane scrollPane = lookup(".scroll-pane").queryAs(ScrollPane.class);
        assertNotNull(scrollPane, "History scroll pane should exist");
        assertTrue(scrollPane.isVisible(), "History scroll pane should be visible");
    }
}
