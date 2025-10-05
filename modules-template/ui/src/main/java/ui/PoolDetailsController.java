package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.Expense;
import core.FileHandler;
import core.Pool;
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

/**
 * Controller for displaying detailed information about a specific pool.
 * Handles the presentation of pool data including participants, expenses, and status.
 */
public class PoolDetailsController {
    
    // FXML UI elements
    @FXML private Label poolDetailsTitle;
    @FXML private VBox poolDetailsContainer;
    @FXML private Button backButton;
    
    // Navigation service
    private NavigationService navigationService;
    
    private Pool currentPool;
    
    // Dynamic UI components created programmatically
    private TextField participantNameField;
    private Button addParticipantButton;
    private Label feedbackLabel;
    
    private TextField expenseNameField;
    private TextField expenseAmountField;
    private ComboBox<String> paidByComboBox;
    private VBox participantCheckboxContainer;
    private Button addExpenseButton;
    private Label expenseFeedbackLabel;
    
    /**
     * Sets the navigation service for this controller.
     */
    public void setNavigationService(NavigationService navigationService) {
        this.navigationService = navigationService;
        // Initialize components when navigation service is set
        initializeAddParticipantComponents();
        initializeAddExpenseComponents();
    }
    
    /**
     * Initializes the UI components for adding participants.
     */
    private void initializeAddParticipantComponents() {
        participantNameField = new TextField();
        participantNameField.setPromptText("Enter participant name");
        participantNameField.setPrefWidth(200);
        
        addParticipantButton = new Button("Add Participant");
        addParticipantButton.setOnAction(e -> handleAddParticipant());
        addParticipantButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand;");
        
        feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");
    }
    
    /**
     * Initializes the UI components for adding expenses.
     */
    private void initializeAddExpenseComponents() {
        expenseNameField = new TextField();
        expenseNameField.setPromptText("Expense name");
        expenseNameField.setPrefWidth(150);
        
        expenseAmountField = new TextField();
        expenseAmountField.setPromptText("Amount");
        expenseAmountField.setPrefWidth(100);
        
        paidByComboBox = new ComboBox<>();
        paidByComboBox.setPromptText("Who paid?");
        paidByComboBox.setPrefWidth(120);
        
        participantCheckboxContainer = new VBox(5);
        
        addExpenseButton = new Button("Add Expense");
        addExpenseButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 8 16;");
        addExpenseButton.setOnAction(e -> handleAddExpense());
        
        expenseFeedbackLabel = new Label();
        expenseFeedbackLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 12px;");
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
        if (currentPool == null) return;
        
        poolDetailsTitle.setText(currentPool.getName());
        poolDetailsContainer.getChildren().clear();
        
        Label participantsTitle = new Label("Participants:");
        participantsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");
        

        VBox participantsContainer = new VBox(5);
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
                participantsContainer.getChildren().add(currentRow);
                currentRow = new HBox(15);
                currentRow.setStyle("-fx-padding: 0 0 0 20;");
                participantsInRow = 0;
            }
        }
        
        if (participantsInRow > 0) {
            participantsContainer.getChildren().add(currentRow);
        }
        
        // Create add participant section
        Label addParticipantTitle = new Label("Add New Participant:");
        addParticipantTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 0 0 5 0;");
        
        HBox addParticipantBox = new HBox(10);
        addParticipantBox.getChildren().addAll(participantNameField, addParticipantButton);
        
        VBox addParticipantSection = new VBox(5);
        addParticipantSection.getChildren().addAll(addParticipantTitle, addParticipantBox, feedbackLabel);
        HBox participantSection = new HBox(30);
        participantSection.setStyle("-fx-alignment: TOP_LEFT;");
        participantSection.getChildren().addAll(participantsContainer, addParticipantSection);
        
        // Expenses
        Label expensesTitle = new Label("Expenses:");
        expensesTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15 0 5 0;");
        
        VBox expensesBox = new VBox(8);
        if (currentPool.getExpenses().isEmpty()) {
            Label noExpensesLabel = new Label("No expenses recorded yet.");
            noExpensesLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666666; -fx-padding: 0 0 0 20;");
            expensesBox.getChildren().add(noExpensesLabel);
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
                
                expensesBox.getChildren().addAll(expenseLabel, participantsLabel);
            }
            
            Label totalLabel = new Label(String.format("Total: $%.2f", totalAmount));
            totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0 0 20; -fx-text-fill: #FF0000");
            expensesBox.getChildren().add(totalLabel);
        }
        
        ScrollPane expensesScrollPane = new ScrollPane(expensesBox);
        expensesScrollPane.setFitToWidth(true);
        expensesScrollPane.setPrefHeight(500);
        expensesScrollPane.setPrefWidth(300);
        expensesScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        expensesScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        expensesScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        Label expenseListTitle = new Label("Current Expenses:");
        expenseListTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 0 0 10 0;");
        
        VBox expenseListSection = new VBox(5);
        expenseListSection.getChildren().addAll(expenseListTitle, expensesScrollPane);
        
        Label addExpenseTitle = new Label("Add New Expense:");
        addExpenseTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 0 0 10 0;");
        
        paidByComboBox.getItems().clear();
        for (User user : currentPool.getUsers()) {
            paidByComboBox.getItems().add(user.getName());
        }
        
        Label participantSelectionLabel = new Label("Who should split this expense?");
        participantSelectionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #000000; -fx-padding: 10 0 5 0;");
        
        participantCheckboxContainer.getChildren().clear();
        for (User user : currentPool.getUsers()) {
            CheckBox checkBox = new CheckBox(user.getName());
            checkBox.setStyle("-fx-text-fill: #000000;");
            checkBox.setSelected(true);
            participantCheckboxContainer.getChildren().add(checkBox);
        }
        
        ScrollPane participantCheckboxScrollPane = new ScrollPane(participantCheckboxContainer);
        participantCheckboxScrollPane.setFitToWidth(true);
        participantCheckboxScrollPane.setPrefHeight(250);
        participantCheckboxScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        participantCheckboxScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        participantCheckboxScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox expenseInputFields = new VBox(10);
        expenseInputFields.getChildren().addAll(expenseNameField, expenseAmountField, paidByComboBox);
        
        VBox expenseCreationSection = new VBox(10);
        expenseCreationSection.setPrefWidth(300);
        expenseCreationSection.getChildren().addAll(
            addExpenseTitle,
            expenseInputFields,
            participantSelectionLabel, 
            participantCheckboxScrollPane, 
            addExpenseButton, 
            expenseFeedbackLabel
        );
        
        expenseListSection.setPrefWidth(300);
        
        HBox expenseMainLayout = new HBox(20);
        expenseMainLayout.setStyle("-fx-alignment: TOP_LEFT;");
        expenseMainLayout.getChildren().addAll(expenseListSection, expenseCreationSection);
        
        poolDetailsContainer.getChildren().addAll( 
            participantsTitle, participantSection,
            expensesTitle, expenseMainLayout
        );
    }
    
    /**
     * Handles adding a new participant to the current pool.
     */
    private void handleAddParticipant() {
        String participantName = participantNameField.getText().trim();
        
        feedbackLabel.setText("");
    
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

            FileHandler.updatePool(currentPool);
        
            participantNameField.clear();
        
            showFeedback("Participant '" + participantName + "' added successfully!", false);
            
            displayPoolDetails();
            
        } catch (IOException e) {
            showFeedback("Failed to save participant: " + e.getMessage(), true);
        } catch (Exception e) {
            showFeedback("Error adding participant: " + e.getMessage(), true);
        }
    }
    
    /**
     * Handles adding a new expense to the current pool.
     */
    private void handleAddExpense() {
        String expenseName = expenseNameField.getText().trim();
        String amountStr = expenseAmountField.getText().trim();
        String paidByName = paidByComboBox.getValue();
        
        expenseFeedbackLabel.setText("");
        
        // Validation
        if (expenseName.isEmpty()) {
            showExpenseFeedback("Please enter an expense name.", true);
            return;
        }
        
        if (amountStr.isEmpty()) {
            showExpenseFeedback("Please enter an amount.", true);
            return;
        }
        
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
            
            FileHandler.updatePool(currentPool);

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
        feedbackLabel.setText(message);
        if (isError) {
            feedbackLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 12px;");
        } else {
            feedbackLabel.setStyle("-fx-text-fill: #388e3c; -fx-font-size: 12px;");
        }
    }
    
    /**
     * Handles the back button action.
     */
    @FXML
    private void handleBackButton() {
        navigationService.navigateTo(NavigationService.ACTIVE_POOLS_VIEW);
    }
}