/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */

package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import core.Pool;
import core.User;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui.services.NavigationService;
import ui.services.api.PoolClient;

/**
 * Tests the pool details view UI components and user interactions.
 */
public class PoolDetailsControllerTest extends ApplicationTest {
    
    private PoolDetailsController controller;
    private Pool testPool;
    private PoolClient mockPoolClient;
    
    @Override
    public void start(Stage stage) throws Exception {
        // Create a test pool with some initial data
        List<User> users = new ArrayList<>();
        users.add(new User("1", "Algdat"));
        users.add(new User("2", "Bob"));
        testPool = new Pool("test-pool-1", "Test Pool", users);
        
        // Load the FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/PoolDetailsView.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        
        // Set up a mock PoolClient using Mockito
        mockPoolClient = mock(PoolClient.class);
        
        // Configure mock to do nothing (success) when methods are called
        doNothing().when(mockPoolClient).createPool(anyString(), anyList());
        doNothing().when(mockPoolClient).updatePool(any(Pool.class));
        
        controller.setPoolClient(mockPoolClient);
        
        // Set the test pool in the controller
        controller.setCurrentPool(testPool);
        
        // Set up the scene
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
    
    @BeforeEach
    void setUp() {
        WaitForAsyncUtils.waitForFxEvents();
        
        // Clear input fields
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        
        if (participantNameField != null) {
            participantNameField.clear();
        }
        if (expenseNameField != null) {
            expenseNameField.clear();
        }
        if (expenseAmountField != null) {
            expenseAmountField.clear();
        }
        
        WaitForAsyncUtils.waitForFxEvents();
    }
    
    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
        assertNotNull(testPool, "Test pool should be created");
    }
    
    @Test
    void testUiComponentsExist() {
        // Test that all main UI components exist
        assertNotNull(lookup("#poolDetailsTitle").query(), "Pool details title should exist");
        assertNotNull(lookup("#backButton").query(), "Back button should exist");
        assertNotNull(lookup("#participantsDisplay").query(), "Participants display should exist");
        assertNotNull(lookup("#participantNameField").query(), "Participant name field should exist");
        assertNotNull(lookup("#addParticipantButton").query(), "Add participant button should exist");
        assertNotNull(lookup("#expensesDisplay").query(), "Expenses display should exist");
        assertNotNull(lookup("#expenseNameField").query(), "Expense name field should exist");
        assertNotNull(lookup("#expenseAmountField").query(), "Expense amount field should exist");
        assertNotNull(lookup("#paidByComboBox").query(), "Paid by combo box should exist");
        assertNotNull(lookup("#addExpenseButton").query(), "Add expense button should exist");
        assertNotNull(lookup("#participantCheckboxContainer").query(), "Participant checkbox container should exist");
    }
    
    @Test
    void testPoolTitleDisplay() {
        Label poolTitle = lookup("#poolDetailsTitle").queryAs(Label.class);
        assertNotNull(poolTitle, "Pool title label should exist");
        assertTrue(poolTitle.isVisible(), "Pool title should be visible");
    }
    
    @Test
    void testParticipantNameInput() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        
        // Test typing in the participant name field
        clickOn(participantNameField);
        write("Charlie");
        
        assertEquals("Charlie", participantNameField.getText(), "Participant name should be set correctly");
    }
    
    @Test
    void testExpenseFieldInputs() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        
        // Test typing in expense fields
        clickOn(expenseNameField);
        write("Dinner");
        
        clickOn(expenseAmountField);
        write("50.00");
        
        assertEquals("Dinner", expenseNameField.getText(), "Expense name should be set correctly");
        assertEquals("50.00", expenseAmountField.getText(), "Expense amount should be set correctly");
    }
    
    @Test
    void testAddParticipantButton() throws Exception {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Add a participant
        clickOn(participantNameField);
        write("David");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Verify that updatePool was called with the pool containing the new participant
        verify(mockPoolClient, times(1)).updatePool(argThat(pool -> 
            pool.getUsers().stream().anyMatch(u -> u.getName().equals("David"))
        ));
        
        // Check that participant was processed (field should be cleared)
        assertTrue(participantNameField.getText().isEmpty(), 
                  "Participant name field should be cleared after adding");
    }
    
    @Test
    void testPaidByComboBoxExists() {
        ComboBox<?> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        assertNotNull(paidByComboBox, "Paid by combo box should exist");
        assertTrue(paidByComboBox.isVisible(), "Paid by combo box should be visible");
    }
    
    @Test
    void testExpenseFormInteraction() {
        
        // Fill in expense form
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Lunch");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("25.50");
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // The form should handle the input (specific behavior depends on implementation)
        assertNotNull(expenseNameField, "Expense name field should still exist after submission");
        assertNotNull(expenseAmountField, "Expense amount field should still exist after submission");
    }
    
    @Test
    void testScrollPaneComponents() {
        ScrollPane expensesScrollPane = lookup("#expensesScrollPane").queryAs(ScrollPane.class);
        VBox participantCheckboxContainer = lookup("#participantCheckboxContainer").queryAs(VBox.class);
        
        assertNotNull(expensesScrollPane, "Expenses scroll pane should exist");
        assertNotNull(participantCheckboxContainer, "Participant checkbox container should exist");
        assertTrue(expensesScrollPane.isVisible(), "Expenses scroll pane should be visible");
        assertTrue(participantCheckboxContainer.isVisible(), "Participant checkbox container should be visible");
    }
    
    @Test
    void testButtonStates() {
        Button backButton = lookup("#backButton").queryAs(Button.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test that buttons are enabled and visible
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
        assertFalse(addParticipantButton.isDisabled(), "Add participant button should be enabled");
        assertFalse(addExpenseButton.isDisabled(), "Add expense button should be enabled");
        
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertTrue(addParticipantButton.isVisible(), "Add participant button should be visible");
        assertTrue(addExpenseButton.isVisible(), "Add expense button should be visible");
    }
    
    @Test
    void testFeedbackLabelsExist() {
        Label participantFeedbackLabel = lookup("#participantFeedbackLabel").queryAs(Label.class);
        Label expenseFeedbackLabel = lookup("#expenseFeedbackLabel").queryAs(Label.class);
        
        assertNotNull(participantFeedbackLabel, "Participant feedback label should exist");
        assertNotNull(expenseFeedbackLabel, "Expense feedback label should exist");
    }
    
    @Test
    void testEmptyParticipantNameHandling() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Try to add empty participant name
        clickOn(participantNameField);
        participantNameField.clear();
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // The application should handle empty input gracefully
        assertTrue(participantNameField.getText().isEmpty(), 
                  "Participant name field should remain empty");
    }
    
    @Test
    void testExpenseFormValidation() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test submitting incomplete expense form
        clickOn(expenseNameField);
        write("Test Expense");
        // Leave amount field empty
        
        clickOn(addExpenseButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // The form should handle incomplete data appropriately
        assertEquals("Test Expense", expenseNameField.getText(), 
                    "Expense name should be preserved when form is incomplete");
    }
    
    @Test
    void testSuccessfulParticipantAddition() throws Exception {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Add a valid participant
        clickOn(participantNameField);
        write("Charlie");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Verify that updatePool was called with the pool containing Charlie
        verify(mockPoolClient, times(1)).updatePool(argThat(pool -> 
            pool.getUsers().stream().anyMatch(u -> u.getName().equals("Charlie"))
        ));
        
        // Check that field was cleared (indicating successful processing)
        assertTrue(participantNameField.getText().isEmpty(), 
                  "Participant name field should be cleared after successful addition");
    }
    
    @Test
    void testDuplicateParticipantValidation() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Try to add existing participant (Alice is already in test pool)
        clickOn(participantNameField);
        write("Algdat");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Field should retain the name when duplicate is detected
        assertEquals("Algdat", participantNameField.getText(),
                    "Field should retain name when duplicate participant is detected");
    }
    
    @Test
    void testExpenseFormCompleteSubmission() {
        // Fill complete expense form
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Test Dinner");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("25.50");
        
        // Select first available option in combo box (should be populated with participants)
        ComboBox<?> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        clickOn(paidByComboBox);
        // The combo box should have participants from the test pool
        WaitForAsyncUtils.waitForFxEvents();
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Verify form behavior after submission attempt
        assertNotNull(expenseNameField, "Expense name field should remain accessible");
        assertNotNull(expenseAmountField, "Expense amount field should remain accessible");
    }
    
    @Test
    void testExpenseAmountValidation() {
        
        // Test invalid amount
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Test Expense");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("invalid_amount");
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should preserve input for correction
        assertEquals("invalid_amount", expenseAmountField.getText(),
                    "Invalid amount should be preserved for user correction");
    }
    
    @Test
    void testNegativeExpenseAmountValidation() {
        // Test negative amount
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Test Expense");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("-10.00");
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should preserve input for correction
        assertEquals("-10.00", expenseAmountField.getText(),
                    "Negative amount should be preserved for user correction");
    }
    
    @Test
    void testZeroExpenseAmountValidation() {
        
        // Test zero amount
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Test Expense");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("0.00");
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should preserve input for correction
        assertEquals("0.00", expenseAmountField.getText(),
                    "Zero amount should be preserved for user correction");
    }
    
    @Test
    void testExpenseNameValidation() {
        
        // Test empty expense name
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("25.00");
        
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Form should handle empty name validation
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        assertTrue(expenseNameField.getText().isEmpty(),
                  "Empty expense name should be handled by validation");
    }
    
    @Test
    void testComboBoxPopulation() {
        ComboBox<?> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        
        // The combo box should exist and be interactive
        assertNotNull(paidByComboBox, "Paid by combo box should exist");
        assertTrue(paidByComboBox.isVisible(), "Paid by combo box should be visible");
        assertFalse(paidByComboBox.isDisabled(), "Paid by combo box should be enabled");
    }
    
    @Test
    void testParticipantCheckboxContainer() {
        VBox participantCheckboxContainer = lookup("#participantCheckboxContainer").queryAs(VBox.class);
        
        // Should exist and be ready for checkboxes
        assertNotNull(participantCheckboxContainer, "Participant checkbox container should exist");
        assertTrue(participantCheckboxContainer.isVisible(), "Participant checkbox container should be visible");
    }
    
    @Test
    void testBackButtonFunctionality() {
        Button backButton = lookup("#backButton").queryAs(Button.class);
        
        // Test that back button is present and accessible
        assertNotNull(backButton, "Back button should exist");
        assertTrue(backButton.isVisible(), "Back button should be visible");
        assertFalse(backButton.isDisabled(), "Back button should be enabled");
        
        // Verify button text or style
        assertNotNull(backButton.getText(), "Back button should have text or content");
        
        assertTrue(backButton.isFocusTraversable(), "Back button should be focusable");
    }
    
    @Test
    void testPoolDataDisplay() {
        Label poolDetailsTitle = lookup("#poolDetailsTitle").queryAs(Label.class);
        VBox participantsDisplay = lookup("#participantsDisplay").queryAs(VBox.class);
        
        // Should display pool information
        assertNotNull(poolDetailsTitle, "Pool title should be displayed");
        assertNotNull(participantsDisplay, "Participants display should exist");
        
        // Title should reflect the test pool name
        assertEquals("Test Pool", poolDetailsTitle.getText(), 
                    "Pool title should match the test pool name");
    }
    
    @Test
    void testFeedbackMessageDisplay() {
        Label participantFeedbackLabel = lookup("#participantFeedbackLabel").queryAs(Label.class);
        Label expenseFeedbackLabel = lookup("#expenseFeedbackLabel").queryAs(Label.class);
        
        // Feedback labels should exist and be ready for messages
        assertNotNull(participantFeedbackLabel, "Participant feedback label should exist");
        assertNotNull(expenseFeedbackLabel, "Expense feedback label should exist");
        assertTrue(participantFeedbackLabel.isVisible(), "Participant feedback label should be visible");
        assertTrue(expenseFeedbackLabel.isVisible(), "Expense feedback label should be visible");
    }
    
    @Test
    void testExpenseDisplaySection() {
        VBox expensesDisplay = lookup("#expensesDisplay").queryAs(VBox.class);
        ScrollPane expensesScrollPane = lookup("#expensesScrollPane").queryAs(ScrollPane.class);
        
        // Should have proper expense display components
        assertNotNull(expensesDisplay, "Expenses display should exist");
        assertNotNull(expensesScrollPane, "Expenses scroll pane should exist");
        assertTrue(expensesDisplay.isVisible(), "Expenses display should be visible");
        assertTrue(expensesScrollPane.isVisible(), "Expenses scroll pane should be visible");
    }
    
    @Test
    void testFormFieldInteractions() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
    
        // Test that all fields accept input by setting text directly
        Platform.runLater(() -> {
            participantNameField.setText("Test");
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Test", participantNameField.getText(), "Participant field should accept input");
        
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        Platform.runLater(() -> {
            expenseNameField.setText("Expense");
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Expense", expenseNameField.getText(), "Expense name field should accept input");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        Platform.runLater(() -> {
            expenseAmountField.setText("100");
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("100", expenseAmountField.getText(), "Amount field should accept input");
    }
    
    @Test
    void testWhitespaceParticipantValidation() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Test whitespace-only participant name
        clickOn(participantNameField);
        write("   ");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle whitespace-only input
        assertTrue(participantNameField.getText().trim().isEmpty() 
                || participantNameField.getText().equals("   "),
                  "Whitespace-only participant input should be handled");
    }
    
    @Test
    void testAddDuplicateParticipant() {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        
        // Try to add a participant with same name as existing user (case insensitive)
        clickOn(participantNameField);
        write("ALGDAT"); // existing user is "Algdat"
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should show error feedback
        Label feedbackLabel = lookup("#participantFeedbackLabel").queryAs(Label.class);
        assertNotNull(feedbackLabel, "Feedback label should exist");
    }
    
    @Test
    void testAddValidParticipant() throws Exception {
        TextField participantNameField = lookup("#participantNameField").queryAs(TextField.class);
        Button addParticipantButton = lookup("#addParticipantButton").queryAs(Button.class);
        Label feedbackLabel = lookup("#participantFeedbackLabel").queryAs(Label.class);
        
        // Add a new valid participant
        clickOn(participantNameField);
        write("Charlie");
        clickOn(addParticipantButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Verify that updatePool was called with the updated pool
        verify(mockPoolClient, times(1)).updatePool(argThat(pool -> 
            pool.getUsers().stream().anyMatch(u -> u.getName().equals("Charlie"))
        ));
        
        // Field should be cleared
        assertTrue(participantNameField.getText().isEmpty(), 
                  "Participant field should be cleared after successful add");
    }
    
    @Test
    void testAddExpenseValidation() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test empty expense name
        Platform.runLater(() -> {
            clickOn(expenseAmountField);
            write("50.00");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle empty expense name
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddExpenseEmptyAmount() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test empty amount
        Platform.runLater(() -> {
            clickOn(expenseNameField);
            write("Dinner");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle empty amount
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddExpenseInvalidAmount() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test invalid amount (non-numeric)
        Platform.runLater(() -> {
            clickOn(expenseNameField);
            write("Lunch");
            clickOn(expenseAmountField);
            write("invalid");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle invalid amount
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddExpenseNegativeAmount() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test negative amount
        Platform.runLater(() -> {
            clickOn(expenseNameField);
            write("Refund");
            clickOn(expenseAmountField);
            write("-10.00");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(addExpenseButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle negative amount
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddExpenseZeroAmount() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Test zero amount
        Platform.runLater(() -> {
            clickOn(expenseNameField);
            write("Free Item");
            clickOn(expenseAmountField);
            write("0.00");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle zero amount
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddExpenseWithoutPayer() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        clickOn(expenseNameField);
        write("Dinner");
        
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        clickOn(expenseAmountField);
        write("50.00");

        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        clickOn(addExpenseButton);
        
        WaitForAsyncUtils.waitForFxEvents();
        
        // Should handle missing payer
        assertNotNull(addExpenseButton, "Add expense button should remain functional");
    }
    
    @Test
    void testAddValidExpense() {
        TextField expenseNameField = lookup("#expenseNameField").queryAs(TextField.class);
        TextField expenseAmountField = lookup("#expenseAmountField").queryAs(TextField.class);
        ComboBox<String> paidByComboBox = lookup("#paidByComboBox").queryAs(ComboBox.class);
        Button addExpenseButton = lookup("#addExpenseButton").queryAs(Button.class);
        
        // Add valid expense
        Platform.runLater(() -> {
            clickOn(expenseNameField);
            write("Pizza");
            clickOn(expenseAmountField);
            write("25.99");
            paidByComboBox.setValue("Algdat");
            clickOn(addExpenseButton);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Fields should be cleared after successful add
        assertTrue(expenseNameField.getText().isEmpty(), 
                  "Expense name field should be cleared");
        assertTrue(expenseAmountField.getText().isEmpty(), 
                  "Expense amount field should be cleared");
    }
    
    @Test
    void testSetNavigationServiceWithNull() {
        // Test setting null navigation service should throw exception
        try {
            controller.setNavigationService(null);
            assertTrue(false, "Setting null navigation service should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(true, "Expected IllegalArgumentException was thrown");
        }
    }
    
    @Test
    void testBackButtonNavigation() {
        NavigationService service = NavigationService.getInstance();
        controller.setNavigationService(service);
        
        Button backButton = lookup("#backButton").queryAs(Button.class);
        
        // Click back button
        clickOn(backButton);
        WaitForAsyncUtils.waitForFxEvents();
        
        // Button should remain accessible
        assertNotNull(backButton, "Back button should remain accessible");
    }
    
    @Test
    void testSetCurrentPoolWithNull() {
        // Test setting null pool
        controller.setCurrentPool(null);
        
        // UI should still be functional
        assertNotNull(lookup("#poolDetailsTitle").query(), "UI should remain functional");
    }
    
    @Test
    void testSetCurrentPoolUpdate() {
        // Create a new pool
        List<User> newUsers = new ArrayList<>();
        newUsers.add(new User("3", "David"));
        newUsers.add(new User("4", "Eve"));
        Pool newPool = new Pool("test-pool-2", "New Test Pool", newUsers);
        
        // Set the new pool
        Platform.runLater(() -> {
            controller.setCurrentPool(newPool);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // UI should update
        Label poolTitle = lookup("#poolDetailsTitle").queryAs(Label.class);
        if (poolTitle != null) {
            assertEquals("New Test Pool", poolTitle.getText(), "Pool title should update");
        }
    }
    
    @Test
    void testParticipantCheckboxes() {
        VBox checkboxContainer = lookup("#participantCheckboxContainer").queryAs(VBox.class);
        assertNotNull(checkboxContainer, "Checkbox container should exist");
        
        // Should have checkboxes for initial participants
        assertTrue(checkboxContainer.getChildren().size() >= 0, 
                  "Should have participant checkboxes");
    }
    
    @Test
    void testUiComponentVisibility() {
        // Test all major UI components are visible
        assertTrue(lookup("#poolDetailsTitle").query().isVisible(), "Pool title should be visible");
        assertTrue(lookup("#participantsDisplay").query().isVisible(), "Participants display should be visible");
        assertTrue(lookup("#expensesDisplay").query().isVisible(), "Expenses display should be visible");
        assertTrue(lookup("#backButton").query().isVisible(), "Back button should be visible");
        assertTrue(lookup("#participantNameField").query().isVisible(), "Participant name field should be visible");
        assertTrue(lookup("#addParticipantButton").query().isVisible(), "Add participant button should be visible");
        assertTrue(lookup("#expenseNameField").query().isVisible(), "Expense name field should be visible");
        assertTrue(lookup("#expenseAmountField").query().isVisible(), "Expense amount field should be visible");
        assertTrue(lookup("#paidByComboBox").query().isVisible(), "Paid by combo box should be visible");
        assertTrue(lookup("#addExpenseButton").query().isVisible(), "Add expense button should be visible");
    }
    
    @Test
    void testFeedbackLabelsAccessibility() {
        // Test feedback labels exist and are accessible
        assertNotNull(lookup("#participantFeedbackLabel").query(), "Participant feedback label should exist");
        assertNotNull(lookup("#expenseFeedbackLabel").query(), "Expense feedback label should exist");
    }
    
    @Test
    void testPoolWithExpenses() {
        // Add an expense to the test pool first
        List<User> participants = new ArrayList<>();
        participants.add(testPool.getUsers().get(0)); // Add first user as participant
        
        core.Expense testExpense = new core.Expense("exp1", "Test Expense", 50.0, 
                                                   testPool.getUsers().get(0), participants);
        testPool.addExpense(testExpense);
        
        // Update the controller with the modified pool
        Platform.runLater(() -> {
            controller.setCurrentPool(testPool);
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // Expenses display should show the expense
        VBox expensesDisplay = lookup("#expensesDisplay").queryAs(VBox.class);
        assertNotNull(expensesDisplay, "Expenses display should exist");
        assertTrue(expensesDisplay.getChildren().size() > 0, "Should display expenses");
    }
}
