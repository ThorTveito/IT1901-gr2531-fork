/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */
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
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * Tests the main menu UI components and basic interactions.
 */
public class MainViewControllerTest extends ApplicationTest {
    
    private MainViewController controller;
    
    @Override
    public void start(Stage stage) throws Exception {
        // Load the FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/MainView.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        
        // Set up the scene
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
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
    void testCreateNewPoolButtonExists() {
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        assertNotNull(newPoolButton, "Create New Pool button should exist");
        assertTrue(newPoolButton.isVisible(), "Create New Pool button should be visible");
        assertTrue(newPoolButton.isManaged(), "Create New Pool button should be managed");
    }
    
    @Test
    void testViewActivePoolsButtonExists() {
        Button activePoolButton = lookup("View Active Pools").queryAs(Button.class);
        assertNotNull(activePoolButton, "View Active Pools button should exist");
        assertTrue(activePoolButton.isVisible(), "View Active Pools button should be visible");
        assertTrue(activePoolButton.isManaged(), "View Active Pools button should be managed");
    }
    
    @Test
    void testAppInfoButtonExists() {
        Button appInfoButton = lookup("App Info").queryAs(Button.class);
        assertNotNull(appInfoButton, "App Info button should exist");
        assertTrue(appInfoButton.isVisible(), "App Info button should be visible");
        assertTrue(appInfoButton.isManaged(), "App Info button should be managed");
    }
    
    @Test
    void testPoolHistoryButtonExists() {
        Button poolHistoryButton = lookup("Pool History").queryAs(Button.class);
        assertNotNull(poolHistoryButton, "Pool History button should exist");
        assertTrue(poolHistoryButton.isVisible(), "Pool History button should be visible");
        assertTrue(poolHistoryButton.isManaged(), "Pool History button should be managed");
    }
    
    @Test
    void testButtonsAreClickable() {
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        Button activePoolButton = lookup("View Active Pools").queryAs(Button.class);
        Button appInfoButton = lookup("App Info").queryAs(Button.class);
        Button poolHistoryButton = lookup("Pool History").queryAs(Button.class);
        
        // Test that buttons respond to clicks (they should not be disabled)
        assertTrue(!newPoolButton.isDisabled(), "Create New Pool button should be enabled");
        assertTrue(!activePoolButton.isDisabled(), "View Active Pools button should be enabled");
        assertTrue(!appInfoButton.isDisabled(), "App Info button should be enabled");
        assertTrue(!poolHistoryButton.isDisabled(), "Pool History button should be enabled");
    }
    
    @Test
    void testButtonStyling() {
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        
        // Test that button has the expected style class
        assertTrue(newPoolButton.getStyleClass().contains("main-button"), 
                  "Button should have main-button style class");
    }
    
    @Test
    void testUILayout() {
        // Test that all expected UI components are present
        assertNotNull(lookup("Create New Pool").query(), "Create New Pool button should be present");
        assertNotNull(lookup("View Active Pools").query(), "View Active Pools button should be present");
        assertNotNull(lookup("App Info").query(), "App Info button should be present");
        assertNotNull(lookup("Pool History").query(), "Pool History button should be present");
    }
    
    @Test
    void testSetNavigationService() {
        // Test that navigation service can be set
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Verify buttons are still accessible
        assertNotNull(lookup("Create New Pool").query(), "Create New Pool button should be accessible");
    }
    
    @Test
    void testNavigationServiceMethods() {
        // Set up navigation service
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Test that controller methods can be called (testing the navigation logic)
        // We're not actually clicking to avoid navigation, but testing the setup
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        Button activePoolButton = lookup("View Active Pools").queryAs(Button.class);
        Button appInfoButton = lookup("App Info").queryAs(Button.class);
        Button poolHistoryButton = lookup("Pool History").queryAs(Button.class);
        
        // Verify all buttons are accessible after navigation service setup
        assertNotNull(newPoolButton, "New Pool button should be accessible");
        assertNotNull(activePoolButton, "Active Pool button should be accessible");
        assertNotNull(appInfoButton, "App Info button should be accessible");
        assertNotNull(poolHistoryButton, "Pool History button should be accessible");
    }
    
    @Test
    void testControllerMethodAccess() {
        // Test navigation service setup
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        // Verify controller is properly initialized
        assertNotNull(controller, "Controller should be initialized");
        
        // Test that we can access UI elements after controller setup
        assertTrue(lookup("Create New Pool").query().isVisible(), "UI should be accessible");
    }
    
    @Test
    void testNavigationMethods() {
        // Set up navigation service
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        

        assertNotNull(controller, "Controller should be accessible");
        
        // Verify buttons are clickable which would trigger the navigation methods
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        Button activePoolButton = lookup("View Active Pools").queryAs(Button.class);
        Button appInfoButton = lookup("App Info").queryAs(Button.class);
        Button poolHistoryButton = lookup("Pool History").queryAs(Button.class);
        
        // These buttons should be ready for interaction
        assertTrue(!newPoolButton.isDisabled(), "New Pool button should be enabled");
        assertTrue(!activePoolButton.isDisabled(), "Active Pool button should be enabled");
        assertTrue(!appInfoButton.isDisabled(), "App Info button should be enabled");
        assertTrue(!poolHistoryButton.isDisabled(), "Pool History button should be enabled");
    }
    
    @Test
    void testButtonClickability() {
        // Set up navigation service
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button newPoolButton = lookup("Create New Pool").queryAs(Button.class);
        Button activePoolButton = lookup("View Active Pools").queryAs(Button.class);
        Button appInfoButton = lookup("App Info").queryAs(Button.class);
        Button poolHistoryButton = lookup("Pool History").queryAs(Button.class);
        
        assertTrue(newPoolButton.isFocusTraversable(), "New Pool button should be focusable");
        assertTrue(activePoolButton.isFocusTraversable(), "Active Pool button should be focusable");
        assertTrue(appInfoButton.isFocusTraversable(), "App Info button should be focusable");
        assertTrue(poolHistoryButton.isFocusTraversable(), "Pool History button should be focusable");
        
        assertNotNull(newPoolButton.getOnAction(), "New Pool button should have action handler");
        assertNotNull(activePoolButton.getOnAction(), "Active Pool button should have action handler");
        assertNotNull(appInfoButton.getOnAction(), "App Info button should have action handler");
        assertNotNull(poolHistoryButton.getOnAction(), "Pool History button should have action handler");
    }
    
    @Test
    void testSetNavigationServiceMethod() {
        // Test the setNavigationService method specifically
        NavigationService service = NavigationService.getInstance();
        
        controller.setNavigationService(service);
        controller.setNavigationService(service); 

        assertNotNull(lookup("Create New Pool").query(), "UI should remain accessible");
        assertNotNull(lookup("View Active Pools").query(), "UI should remain accessible");
        assertNotNull(lookup("App Info").query(), "UI should remain accessible");
        assertNotNull(lookup("Pool History").query(), "UI should remain accessible");
    }
}
