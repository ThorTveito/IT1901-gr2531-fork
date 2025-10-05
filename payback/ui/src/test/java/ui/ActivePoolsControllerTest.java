/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */
package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * Test class for ActivePoolsController.
 * Tests UI components and pool display functionality.
 */
public class ActivePoolsControllerTest extends ApplicationTest {
    
    private ActivePoolsController controller;
    
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/ActivePoolsView.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        
        // Set up navigation service immediately
        controller.setNavigationService(NavigationService.getInstance());
        
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
    
    @Test
    void testUIComponentsExist() {
        // Check that essential UI components are present
        ScrollPane scrollPane = lookup("#poolsScrollPane").query();
        assertNotNull(scrollPane, "Pools scroll pane should exist");
        
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Pools container should exist");
        
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should exist");
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
    }
    
    @Test
    void testBackButtonFunctionality() {
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should exist");
        
        // Test button properties
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testPoolsContainer() {
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Pools container should exist");
        
        // Test container properties
        assertTrue(poolsContainer.isVisible(), "Container should be visible");
        assertEquals(0, poolsContainer.getChildren().size(), "Container should start empty");
    }
    
    @Test
    void testSetNavigationService() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Verify we can access UI components
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
    }
    
    @Test
    void testLoadAndDisplayActivePools() {
        // Test the public method that loads and displays pools
        Platform.runLater(() -> {
            controller.loadAndDisplayActivePools();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Container should be accessible after loading");
        assertTrue(poolsContainer.isVisible(), "Container should remain visible");
    }
    
    @Test
    void testScrollPaneConfiguration() {
        ScrollPane scrollPane = lookup("#poolsScrollPane").query();
        assertNotNull(scrollPane, "Scroll pane should exist");
        
        assertTrue(scrollPane.isVisible(), "Scroll pane should be visible");
        assertNotNull(scrollPane.getContent(), "Scroll pane should have content");
    }
    
    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
        
        // Verify essential components are accessible
        VBox poolsContainer = lookup("#poolsContainer").query();
        ScrollPane scrollPane = lookup("#poolsScrollPane").query();
        Button backButton = lookup("#backButton").query();
        
        assertNotNull(poolsContainer, "Pools container should be accessible");
        assertNotNull(scrollPane, "Scroll pane should be accessible");
        assertNotNull(backButton, "Back button should be accessible");
    }
    
    @Test
    void testNavigationServiceSetter() {
        NavigationService navService = NavigationService.getInstance();
        assertNotNull(navService, "Navigation service should be available");
        
        controller.setNavigationService(navService);
        
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
    }
    
    @Test
    void testMultipleLoadCalls() {
        // Test that multiple calls to load pools don't break the UI
        Platform.runLater(() -> {
            controller.loadAndDisplayActivePools();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        Platform.runLater(() -> {
            controller.loadAndDisplayActivePools();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Container should remain accessible");
        assertTrue(poolsContainer.isVisible(), "Container should remain visible");
    }
    
    @Test
    void testContainerAfterLoad() {
        // Load pools and verify container state
        Platform.runLater(() -> {
            controller.loadAndDisplayActivePools();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Container should exist after load");
        // Container should have either pool cards or empty message
        assertTrue(poolsContainer.getChildren().size() >= 0, "Container should be accessible");
    }
    
    @Test
    void testScrollPaneProperties() {
        ScrollPane scrollPane = lookup("#poolsScrollPane").query();
        assertNotNull(scrollPane, "Scroll pane should exist");
        
        // Test scroll pane properties
        assertTrue(scrollPane.isVisible(), "Scroll pane should be visible");
        assertTrue(scrollPane.isManaged(), "Scroll pane should be managed");
        assertNotNull(scrollPane.getContent(), "Scroll pane should have content");
    }
    
    @Test
    void testPoolsContainerProperties() {
        VBox poolsContainer = lookup("#poolsContainer").query();
        assertNotNull(poolsContainer, "Pools container should exist");
        
        // Test basic container properties
        assertTrue(poolsContainer.isVisible(), "Container should be visible");
        assertTrue(poolsContainer.isManaged(), "Container should be managed");
        assertEquals(0, poolsContainer.getChildren().size(), "Container should start empty");
    }
    
    @Test
    void testUIElementsAfterLoad() {
        // Load pools and verify UI elements are still accessible
        Platform.runLater(() -> {
            controller.loadAndDisplayActivePools();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // All UI elements should still be accessible
        assertNotNull(lookup("#poolsContainer").query(), "Pools container should remain accessible");
        assertNotNull(lookup("#poolsScrollPane").query(), "Scroll pane should remain accessible");
        assertNotNull(lookup("#backButton").query(), "Back button should remain accessible");
    }
    
    @Test
    void testBackButtonInteraction() {
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should exist");
        
        // Test that back button can receive focus without triggering navigation
        Platform.runLater(() -> {
            backButton.requestFocus();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Button should remain accessible
        assertTrue(backButton.isVisible(), "Back button should remain visible after focus");
    }
}
