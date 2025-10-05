/**
 * AI: Claude Sonnet 4 used for test generation.
 * Comprehensive test coverage for AppInfoController UI functionality.
 */
package ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * Test class for AppInfoController.
 * Tests UI components and navigation functionality.
 */
public class AppInfoControllerTest extends ApplicationTest {
    
    private AppInfoController controller;
    
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/AppInfoView.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        
        // Set up navigation service immediately
        controller.setNavigationService(NavigationService.getInstance());
        
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
    
    @Test
    void testBackButtonExists() {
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
    void testSetNavigationService() {
        NavigationService service = NavigationService.getInstance();
        assertNotNull(service, "Navigation service should be available");
        
        // This should not throw an exception
        controller.setNavigationService(service);
        
        // Verify we can access UI components after setting navigation service
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
    }
    
    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
        
        // Verify back button is accessible
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
    }
    
    @Test
    void testBackButtonProperties() {
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should exist");
        
        // Test essential button properties
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(backButton.isManaged(), "Back button should be managed");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
    }
    
    @Test
    void testAppInfoViewLoaded() {
        // Verify that the AppInfo view is properly loaded
        assertNotNull(controller, "AppInfo controller should be loaded");
        
        // Check for the presence of essential UI components
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be present in AppInfo view");
    }
    
    @Test
    void testNavigationServiceSetup() {
        NavigationService navService = NavigationService.getInstance();
        
        // Test setting navigation service multiple times
        controller.setNavigationService(navService);
        controller.setNavigationService(navService);
        
        // Should not cause issues and button should remain accessible
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should remain accessible");
        assertTrue(backButton.isVisible(), "Back button should remain visible");
    }
    
    @Test
    void testUIComponentAccess() {
        // Test that all UI components are accessible
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
        
        // Verify button can receive focus
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testBackButtonInteraction() {
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should exist");
        
        // Test button state without triggering navigation
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(backButton.isManaged(), "Back button should be managed");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
    }
    
    @Test
    void testMultipleNavigationServiceCalls() {
        NavigationService service = NavigationService.getInstance();
        
        // Test multiple calls to setNavigationService
        controller.setNavigationService(service);
        controller.setNavigationService(service);
        controller.setNavigationService(service);
        
        // UI should remain stable
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should remain accessible");
        assertTrue(backButton.isVisible(), "Back button should remain visible");
    }
}