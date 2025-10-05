/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */
package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * Tests the new pool creation UI components and interactions.
 */
public class NewPoolControllerTest extends ApplicationTest {
    
    private NewPoolController controller;
    
    @Override
    public void start(Stage stage) throws Exception {
        // Load the FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/NewPoolView.fxml"));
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
        
        // Clear any existing data
        TextField poolNameField = lookup("#poolNameField").queryAs(TextField.class);
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        
        if (poolNameField != null) {
            poolNameField.clear();
        }
        if (participantNameField != null) {
            participantNameField.clear();
        }
        
        WaitForAsyncUtils.waitForFxEvents();
    }
    
    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
    }
    
    @Test
    void testUIComponentsExist() {
        // Test that all main UI components exist
        assertNotNull(lookup("#poolNameField").query(), "Pool name field should exist");
        assertNotNull(lookup("#participantNameField").query(), "Participant name field should exist");
        assertNotNull(lookup("#addParticipantButton").query(), "Add participant button should exist");
        assertNotNull(lookup("#participantsList").query(), "Participants list should exist");
        assertNotNull(lookup("#createPoolButton").query(), "Create pool button should exist");
        assertNotNull(lookup("#backButton").query(), "Back button should exist");
    }
    
    @Test
    void testPoolNameInput() {
        TextField poolNameField = lookup("#poolNameField").queryAs(TextField.class);
        
        // Test typing in the pool name field
        clickOn(poolNameField);
        write("Test Pool");
        
        assertEquals("Test Pool", poolNameField.getText(), "Pool name should be set correctly");
    }
    
    @Test
    void testParticipantNameInput() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        
        // Test typing in the participant name field
        clickOn(participantNameField);
        write("John Snow");
        
        assertEquals("John Snow", participantNameField.getText(), "Participant name should be set correctly");
    }
    
    @Test
    void testAddParticipantButton() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        
        // Get initial participant count
        int initialCount = participantsList.getChildren().size();
        
        // Add a participant
        clickOn(participantNameField);
        write("Blue Face");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Check that participant was added to the list
        assertTrue(participantsList.getChildren().size() > initialCount, 
                  "Participant should be added to the list");
        
        // Check that the text field was cleared
        assertTrue(participantNameField.getText().isEmpty(), 
                  "Participant name field should be cleared after adding");
    }
    
    @Test
    void testAddMultipleParticipants() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        
        int initialCount = participantsList.getChildren().size();
        
        // Add multiple participants
        String[] participants = {"Algdat", "Bob"};
        
        for (String participant : participants) {
            clickOn(participantNameField);
            participantNameField.clear();
            write(participant);
            clickOn(addParticipantButton);
            WaitForAsyncUtils.waitForFxEvents();
        }
        
        // Check that all participants were added
        assertEquals(initialCount + participants.length, participantsList.getChildren().size(),
                    "All participants should be added to the list");
    }
    
    @Test
    void testEmptyParticipantNameHandling() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        
        int initialCount = participantsList.getChildren().size();
        
        // Try to add empty participant name
        clickOn(participantNameField);
        participantNameField.clear();
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Check that no participant was added
        assertEquals(initialCount, participantsList.getChildren().size(),
                    "Empty participant name should not be added");
    }
    
    @Test
    void testButtonsAreEnabled() {
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        Button createPoolButton = lookup("#createPoolButton").queryAs(Button.class);
        Button backButton = lookup("#backButton").queryAs(Button.class);
        
        assertTrue(!addParticipantButton.isDisabled(), "Add participant button should be enabled");
        assertTrue(!createPoolButton.isDisabled(), "Create pool button should be enabled");
        assertTrue(!backButton.isDisabled(), "Back button should be enabled");
    }
    
    @Test
    void testUIComponentsAreVisible() {
        TextField poolNameField = lookup("#poolNameField").queryAs(TextField.class);
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        VBox participantsList = lookup("#participantsList").queryAs(VBox.class);
        Button createPoolButton = lookup("#createPoolButton").queryAs(Button.class);
        Button backButton = lookup("#backButton").queryAs(Button.class);
        
        assertTrue(poolNameField.isVisible(), "Pool name field should be visible");
        assertTrue(participantNameField.isVisible(), "Participant name field should be visible");
        assertTrue(addParticipantButton.isVisible(), "Add participant button should be visible");
        assertTrue(participantsList.isVisible(), "Participants list should be visible");
        assertTrue(createPoolButton.isVisible(), "Create pool button should be visible");
        assertTrue(backButton.isVisible(), "Back button should be visible");
    }
    
    @Test
    void testCleanFormMethod() {
        // Add some text to the fields first
        TextField poolNameField = lookup("#poolNameField").queryAs(TextField.class);
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        
        clickOn(poolNameField).write("Test Pool");
        clickOn(participantNameField).write("Test Participant");
        
        // Verify fields have content
        assertEquals("Test Pool", poolNameField.getText(), "Pool name field should have text");
        assertEquals("Test Participant", participantNameField.getText(), "Participant field should have text");
        
        // Call the cleanForm method on FX thread
        Platform.runLater(() -> {
            controller.cleanForm();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Verify fields are cleared
        assertEquals("", poolNameField.getText(), "Pool name field should be cleared");
        assertEquals("", participantNameField.getText(), "Participant field should be cleared");
    }
    
    @Test
    void testSetNavigationService() {
        // Test that navigation service can be set without errors
        NavigationService service = NavigationService.getInstance();
        
        // This should not throw an exception
        controller.setNavigationService(service);
        
        // Verify UI components are still accessible
        assertNotNull(lookup("#poolNameField").query(), "Pool name field should remain accessible");
        assertNotNull(lookup("#createPoolButton").query(), "Create pool button should remain accessible");
        assertNotNull(lookup("#backButton").query(), "Back button should remain accessible");
    }
}
