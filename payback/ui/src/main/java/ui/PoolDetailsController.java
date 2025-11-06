package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.Expense;
import core.Pool;
import core.Settler;
import core.Transaction;
import core.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.services.NavigationService;
import ui.services.api.PoolClient;

/**
 * Controller for displaying detailed information about a specific pool.
 * Handles the presentation of pool data including participants, expenses, and status.
 */
public class PoolDetailsController {
    
    // FXML UI elements
    @FXML private Label poolDetailsTitle;
    @FXML private VBox participantsDisplay;
    @FXML private VBox expensesDisplay;
    @FXML private ScrollPane expensesScrollPane;
    @FXML private Button backButton;
    @FXML private Button closePoolButton;
    @FXML private VBox settlementDisplay;
    @FXML private ScrollPane settlementScrollPane;
    
    // FXML Form elements
    @FXML private TextField participantNameField;
    @FXML private Button addParticipantButton;
    @FXML private Label participantFeedbackLabel;
    @FXML private TextField expenseNameField;
    @FXML private TextField expenseAmountField;
    @FXML private ComboBox<String> paidByComboBox;
    @FXML private VBox participantCheckboxContainer;
    @FXML private Button addExpenseButton;
    @FXML private Label expenseFeedbackLabel;
    
    // Navigation service and server client
    private NavigationService navigationService;
    private PoolClient poolClient;
    
    private Pool currentPool;
    
    /**
     * Sets the navigation service for this controller.
     *
     * @param navigationService the navigation service to set
     */
    public void setNavigationService(NavigationService navigationService) {
        if (navigationService == null) {
            throw new IllegalArgumentException("Navigation service cannot be null");
        }
        this.navigationService = navigationService;
    }

    /**
     * Sets the pool client for this controller.
     */
    public void setPoolClient(PoolClient poolClient) {
        this.poolClient = poolClient;
    }

    /**
     * Sets the current pool and displays its details.
     */
    public void setCurrentPool(Pool pool) {
        this.currentPool = pool;
        displayPoolDetails();
    }
    
    /**
     * Displays detailed information about the current pool.
     */
    private void displayPoolDetails() {
        if (currentPool == null) {
            return;
        }
        
        poolDetailsTitle.setText(currentPool.getName());
        
        // Update participants display
        updateParticipantsDisplay();
        
        // Update expenses display  
        updateExpensesDisplay();
        
        // Update settlement display
        updateSettlementDisplay();
        
        // Update form dropdowns
        updateFormDropdowns();
    }
    
    /**
     * Updates the participants display section.
     */
    private void updateParticipantsDisplay() {
        participantsDisplay.getChildren().clear();
        
        HBox currentRow = new HBox(15);
        currentRow.setStyle("-fx-padding: 0 0 0 20;");
        
        int participantsInRow = 0;
        final int maxParticipantsPerRow = 4;
        
        for (User user : currentPool.getUsers()) {
            Label userLabel = new Label("• " + user.getName());
            userLabel.setStyle("-fx-font-size: 14px;");
            currentRow.getChildren().add(userLabel);
            participantsInRow++;
            
            if (participantsInRow >= maxParticipantsPerRow) {
                participantsDisplay.getChildren().add(currentRow);
                currentRow = new HBox(15);
                currentRow.setStyle("-fx-padding: 0 0 0 20;");
                participantsInRow = 0;
            }
        }
        
        if (participantsInRow > 0) {
            participantsDisplay.getChildren().add(currentRow);
        }
    }
    
    /**
     * Updates the expenses display section.
     */
    private void updateExpensesDisplay() {
        expensesDisplay.getChildren().clear();
        
        if (currentPool.getExpenses().isEmpty()) {
            Label noExpensesLabel = new Label("No expenses recorded yet.");
            noExpensesLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666; -fx-padding: 0 0 0 20;");
            expensesDisplay.getChildren().add(noExpensesLabel);
        } else {
            double totalAmount = 0;
            for (Expense expense : currentPool.getExpenses()) {
                totalAmount += expense.getAmount();
                
                Label expenseLabel = new Label(String.format("• %s: $%.2f (paid by %s)", 
                    expense.getName(), expense.getAmount(), expense.getPaidBy().getName()));
                expenseLabel.setStyle("-fx-font-size: 14px; -fx-padding: 0 0 0 20; -fx-text-fill: #000000;");
                
                String participants = expense.getParticipants().size() + " participants";
               
                Label participantsLabel = new Label(participants);
                participantsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666; -fx-padding: 0 0 0 40;");
                
                expensesDisplay.getChildren().addAll(expenseLabel, participantsLabel);
            }
            
            Label totalLabel = new Label(String.format("Total: $%.2f", totalAmount));
            totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0 0 20; -fx-text-fill: #FF0000");
            expensesDisplay.getChildren().add(totalLabel);
        }
    }
    
    /**
     * Updates the settlement display section using the Settler class.
     */
    private void updateSettlementDisplay() {
        settlementDisplay.getChildren().clear();
        
        if (currentPool.getExpenses().isEmpty()) {
            Label noSettlementLabel = new Label("No settlements needed - no expenses recorded yet.");
            noSettlementLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666; -fx-padding: 0 0 0 20;");
            settlementDisplay.getChildren().add(noSettlementLabel);
            return;
        }
        
        try {
            Settler settler = new Settler(currentPool);
            ArrayList<Transaction> transactions = settler.settle();
            
            if (transactions.isEmpty()) {
                Label noSettlementLabel = new Label("No settlements needed - all expenses are already balanced!");
                noSettlementLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #388e3c; -fx-padding: 0 0 0 20;");
                settlementDisplay.getChildren().add(noSettlementLabel);
            } else {
                Label settlementHeaderLabel = new Label("Settlement Transactions:");
                settlementHeaderLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 0 0 10 20; -fx-text-fill: #000000;");
                settlementDisplay.getChildren().add(settlementHeaderLabel);
                
                for (Transaction transaction : transactions) {
                    Label transactionLabel = new Label(String.format("• %s owes %s: $%.2f", 
                        transaction.getSender().getName(), 
                        transaction.getReceiver().getName(), 
                        transaction.getAmount()));
                    transactionLabel.setStyle("-fx-font-size: 14px; -fx-padding: 0 0 5 20; -fx-text-fill: #000000;");
                    settlementDisplay.getChildren().add(transactionLabel);
                }
                
                Label summaryLabel = new Label(String.format("Total transactions needed: %d", transactions.size()));
                summaryLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666; -fx-padding: 10 0 0 20;");
                settlementDisplay.getChildren().add(summaryLabel);
            }
            
        } catch (Exception e) {
            Label errorLabel = new Label("Error calculating settlements: " + e.getMessage());
            errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #d32f2f; -fx-padding: 0 0 0 20;");
            settlementDisplay.getChildren().add(errorLabel);
        }
    }
    
    /**
     * Updates the form dropdown and checkbox options.
     */
    private void updateFormDropdowns() {
        // Update paid by combo box
        paidByComboBox.getItems().clear();
        for (User user : currentPool.getUsers()) {
            paidByComboBox.getItems().add(user.getName());
        }
        
        // Update participant checkboxes
        participantCheckboxContainer.getChildren().clear();
        for (User user : currentPool.getUsers()) {
            CheckBox checkBox = new CheckBox(user.getName());
            checkBox.setStyle("-fx-text-fill: #000000;");
            checkBox.setSelected(true);
            participantCheckboxContainer.getChildren().add(checkBox);
        }
    }
    
    /**
     * Handles adding a new participant to the current pool.
     */
    @FXML
    private void handleAddParticipant() {
        String participantName = participantNameField.getText().trim();
        
        participantFeedbackLabel.setText("");
    
        if (participantName.isEmpty()) {
            showFeedback("Please enter a participant name.", true);
            return;
        }
        
        for (User existingUser : currentPool.getUsers()) {
            if (existingUser.getName().equalsIgnoreCase(participantName)) {
                showFeedback("A participant with this name already exists.", true);
                return;
            }
        }
        
        try {
            String uniqueId = UUID.randomUUID().toString();
            User newUser = new User(uniqueId, participantName);

            currentPool.addUser(newUser);

            poolClient.updatePool(currentPool);
        
            participantNameField.clear();
        
            showFeedback("Participant '" + participantName + "' added successfully!", false);
            
            displayPoolDetails();
            
        } catch (IOException e) {
            showFeedback("Failed to save participant: " + e.getMessage(), true);
        } catch (InterruptedException e) {                      // <-- ADD
            Thread.currentThread().interrupt();
            showFeedback("Save interrupted.", true);
        } catch (Exception e) {
            showFeedback("Error adding participant: " + e.getMessage(), true);
        }
    }
    
    /**
     * Handles adding a new expense to the current pool.
     */
    @FXML
    private void handleAddExpense() {
        expenseFeedbackLabel.setText("");
        
        // Validation
        String expenseName = expenseNameField.getText().trim();
        if (expenseName.isEmpty()) {
            showExpenseFeedback("Please enter an expense name.", true);
            return;
        }
        
        String amountStr = expenseAmountField.getText().trim();
        if (amountStr.isEmpty()) {
            showExpenseFeedback("Please enter an amount.", true);
            return;
        }
        
        String paidByName = paidByComboBox.getValue();
        if (paidByName == null || paidByName.isEmpty()) {
            showExpenseFeedback("Please select who paid for this expense.", true);
            return;
        }
        
        // Parse amount
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showExpenseFeedback("Amount must be greater than 0.", true);
                return;
            }
        } catch (NumberFormatException e) {
            showExpenseFeedback("Please enter a valid amount.", true);
            return;
        }
        
        User paidBy = currentPool.getUsers().stream()
                .filter(u -> u.getName().equals(paidByName))
                .findFirst()
                .orElse(null);
        
        if (paidBy == null) {
            showExpenseFeedback("Selected payer not found.", true);
            return;
        }
        
        List<User> selectedParticipants = new ArrayList<>();
        for (int i = 0; i < participantCheckboxContainer.getChildren().size(); i++) {
            CheckBox checkBox = (CheckBox) participantCheckboxContainer.getChildren().get(i);
            if (checkBox.isSelected()) {
                String participantName = checkBox.getText();
                User participant = currentPool.getUsers().stream()
                        .filter(u -> u.getName().equals(participantName))
                        .findFirst()
                        .orElse(null);
                if (participant != null) {
                    selectedParticipants.add(participant);
                }
            }
        }
        
        if (selectedParticipants.isEmpty()) {
            showExpenseFeedback("Please select at least one participant for this expense.", true);
            return;
        }
        
        try {
            Expense expense = new Expense(
                    UUID.randomUUID().toString(),
                    expenseName,
                    amount,
                    paidBy,
                    selectedParticipants
            );
            
            currentPool.addExpense(expense);
            
            poolClient.updatePool(currentPool);

            expenseNameField.clear();
            expenseAmountField.clear();
            paidByComboBox.setValue(null);

            for (int i = 0; i < participantCheckboxContainer.getChildren().size(); i++) {
                CheckBox checkBox = (CheckBox) participantCheckboxContainer.getChildren().get(i);
                checkBox.setSelected(true);
            }
            
            showExpenseFeedback("Expense '" + expenseName + "' added successfully!", false);

            displayPoolDetails();
            
        } catch (IOException e) {
            showExpenseFeedback("Failed to save expense: " + e.getMessage(), true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showExpenseFeedback("Save interrupted.", true);
        } catch (Exception e) {
            showExpenseFeedback("Error adding expense: " + e.getMessage(), true);
        }
    }
    
    /**
     * Shows feedback message for expense operations.
     *
     * @param message the message to display
     * @param isError whether this is an error message
     */
    private void showExpenseFeedback(String message, boolean isError) {
        expenseFeedbackLabel.setText(message);
        if (isError) {
            expenseFeedbackLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 12px;");
        } else {
            expenseFeedbackLabel.setStyle("-fx-text-fill: #388e3c; -fx-font-size: 12px;");
        }
    }
    
    /**
     * Shows feedback message to the user.
     *
     * @param message the message to display
     * @param isError whether this is an error message
     */
    private void showFeedback(String message, boolean isError) {
        participantFeedbackLabel.setText(message);
        if (isError) {
            participantFeedbackLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 12px;");
        } else {
            participantFeedbackLabel.setStyle("-fx-text-fill: #388e3c; -fx-font-size: 12px;");
        }
    }
    
    /**
     * Handles the back button action.
     */
    @FXML
    private void handleBackButton() {
        navigationService.navigateTo(NavigationService.ACTIVE_POOLS_VIEW);
    }
    
    /**
     * Handles the close pool button action.
     * Closes the current pool by setting its active status to false.
     * Calculates and stores settlement transactions before closing.
     */
    @FXML
    private void handleClosePoolButton() {
        if (currentPool == null) {
            return;
        }
        
        try {
            // Calculate settlement transactions
            Settler settler = new Settler(currentPool);
            ArrayList<Transaction> transactions = settler.settle();
            
            // Store the transactions in the pool
            currentPool.setTransactions(transactions);
            
            // Set the pool as inactive
            currentPool.setActive(false);
            
            // Update the pool through server
            poolClient.updatePool(currentPool);
            
            // Navigate back to active pools view
            navigationService.navigateTo(NavigationService.ACTIVE_POOLS_VIEW);
            
        } catch (IOException e) {
            // Handle error - could show a dialog or error message
            System.err.println("Failed to close pool: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Close interrupted");
        } catch (Exception e) {
            System.err.println("Error closing pool: " + e.getMessage());
        }
    }
}