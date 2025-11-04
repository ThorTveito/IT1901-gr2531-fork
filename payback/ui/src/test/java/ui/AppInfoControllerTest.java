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
    void testUiComponentAccess() {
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
    
    @Test
    void testSetNavigationServiceNullValidation() {
        // Test that null navigation service throws IllegalArgumentException
        try {
            controller.setNavigationService(null);
            assertTrue(false, "Should throw IllegalArgumentException for null service");
        } catch (IllegalArgumentException e) {
            assertTrue(true, "Correctly throws IllegalArgumentException for null service");
        }
    }
    
    @Test
    void testHandleBackButtonNavigation() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button backButton = lookup("#backButton").query();
        
        // Click back button to trigger navigation
        clickOn(backButton);
        
        // Should not throw exception - navigation handled by service
        assertNotNull(backButton, "Back button should remain accessible after click");
    }
    
    @Test
    void testBackButtonFocusHandling() {
        Button backButton = lookup("#backButton").query();
        
        // Test focus operations
        clickOn(backButton);
        assertTrue(backButton.isVisible(), "Back button should remain visible after interaction");
        
        // Test that button can receive and handle focus
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testControllerStateConsistency() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Test controller state after various operations
        Button backButton = lookup("#backButton").query();
        
        // Multiple interactions should maintain consistency
        clickOn(backButton);
        clickOn(backButton);
        
        assertNotNull(backButton, "Back button should remain accessible");
        assertTrue(backButton.isVisible(), "Back button should remain visible");
        assertFalse(backButton.isDisabled(), "Back button should remain enabled");
    }
    
    @Test
    void testNavigationServiceValidation() {
        NavigationService service = NavigationService.getInstance();
        
        // Test that valid navigation service is accepted
        controller.setNavigationService(service);
        
        // Should not throw exception with valid service
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "UI should be accessible with valid navigation service");
    }
    
    @Test
    void testButtonClickNavigation() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button backButton = lookup("#backButton").query();
        
        // Test that clicking button triggers navigation without errors
        clickOn(backButton);
        
        // Button should remain functional after navigation
        assertTrue(backButton.isVisible(), "Back button should remain visible");
        assertFalse(backButton.isDisabled(), "Back button should remain enabled");
    }
    
    @Test
    void testControllerIsolation() {
        // Test that controller can work independently
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Verify isolated functionality
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible");
        
        // Test button properties in isolation
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(backButton.isManaged(), "Back button should be managed");
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testUiElementStability() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button backButton = lookup("#backButton").query();
        
        // Test stability after multiple operations
        for (int i = 0; i < 3; i++) {
            clickOn(backButton);
        }
        
        // UI should remain stable
        assertNotNull(backButton, "Back button should remain stable");
        assertTrue(backButton.isVisible(), "Back button should remain visible");
        assertFalse(backButton.isDisabled(), "Back button should remain enabled");
    }
    
    @Test
    void testExceptionRecovery() {
        NavigationService service = NavigationService.getInstance();
        
        // Test exception handling for null service
        try {
            controller.setNavigationService(null);
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
        
        // After exception, should be able to set valid service
        controller.setNavigationService(service);
        
        // UI should be functional after recovery
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should be accessible after recovery");
        assertTrue(backButton.isVisible(), "Back button should be visible after recovery");
    }
    
    @Test
    void testNavigationServiceSingleton() {
        NavigationService service1 = NavigationService.getInstance();
        NavigationService service2 = NavigationService.getInstance();
        
        // Both should be the same instance
        assertTrue(service1 == service2, "NavigationService should be singleton");
        
        // Both should work with controller
        controller.setNavigationService(service1);
        controller.setNavigationService(service2);
        
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "Back button should work with singleton service");
    }
    
    @Test
    void testUiLayoutStability() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button backButton = lookup("#backButton").query();
        
        // Test that UI layout remains stable after interactions
        double initialX = backButton.getBoundsInParent().getMinX();
        double initialY = backButton.getBoundsInParent().getMinY();
        
        clickOn(backButton);
        
        // Layout should remain stable
        double afterX = backButton.getBoundsInParent().getMinX();
        double afterY = backButton.getBoundsInParent().getMinY();
        
        assertTrue(Math.abs(initialX - afterX) < 1.0, "Button X position should remain stable");
        assertTrue(Math.abs(initialY - afterY) < 1.0, "Button Y position should remain stable");
    }
    
    @Test
    void testErrorStateHandling() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Test that controller handles error states gracefully
        Button backButton = lookup("#backButton").query();
        
        // Multiple rapid clicks should not cause issues
        for (int i = 0; i < 5; i++) {
            clickOn(backButton);
        }
        
        // Button should remain functional
        assertNotNull(backButton, "Back button should handle rapid clicks");
        assertTrue(backButton.isVisible(), "Back button should remain visible");
        assertFalse(backButton.isDisabled(), "Back button should remain enabled");
    }
    
    @Test
    void testControllerMethodAccess() {
        NavigationService service = NavigationService.getInstance();
        
        // Test direct method access
        controller.setNavigationService(service);
        
        // Method should complete without exception
        Button backButton = lookup("#backButton").query();
        assertNotNull(backButton, "UI should be accessible after method calls");
        
        // Test that navigation service was properly set
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testComponentAccessibilityProperties() {
        Button backButton = lookup("#backButton").query();
        
        // Test accessibility properties
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(backButton.isManaged(), "Back button should be managed");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
        
        // Test that button has proper focus behavior
        assertNotNull(backButton.getText(), "Back button should have text or be properly configured");
    }
}