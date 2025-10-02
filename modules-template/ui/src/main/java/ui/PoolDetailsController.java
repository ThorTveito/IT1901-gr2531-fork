package ui;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import core.Expense;
import core.FileHandler;
import core.Pool;
import core.User;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for displaying detailed information about a specific pool.
 * Handles the presentation of pool data including participants, expenses, and status.
 */
public class PoolDetailsController {
    
    private Label poolTitleLabel;
    private VBox poolDetailsContainer;
    
    // Navigation callback
    private Runnable onNavigateBack;
    
    private Pool currentPool;
    
    private TextField participantNameField;
    private Button addParticipantButton;
    private Label feedbackLabel;
    
    /**
     * Initializes the controller with UI elements and navigation callback.
     */
    public void initialize(Label poolTitleLabel, VBox poolDetailsContainer, Runnable onNavigateBack) {
        this.poolTitleLabel = poolTitleLabel;
        this.poolDetailsContainer = poolDetailsContainer;
        this.onNavigateBack = onNavigateBack;
        
        
        initializeAddParticipantComponents();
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
        
        poolTitleLabel.setText(currentPool.getName());
        poolDetailsContainer.getChildren().clear();
        
        Label participantsTitle = new Label("Participants:");
        participantsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");
        
        // Participant
        VBox participantsBox = new VBox(5);
        for (User user : currentPool.getUsers()) {
            Label userLabel = new Label("• " + user.getName());
            userLabel.setStyle("-fx-font-size: 14px; -fx-padding: 0 0 0 20;");
            participantsBox.getChildren().add(userLabel);
        }
        
        Label addParticipantTitle = new Label("Add New Participant:");
        addParticipantTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");
        
        HBox addParticipantBox = new HBox(10);
        addParticipantBox.setStyle("-fx-padding: 0 0 0 20;");
        addParticipantBox.getChildren().addAll(participantNameField, addParticipantButton);
        
        VBox participantSection = new VBox(5);
        participantSection.getChildren().addAll(participantsBox, addParticipantTitle, addParticipantBox, feedbackLabel);
        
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
                expenseLabel.setStyle("-fx-font-size: 14px; -fx-padding: 0 0 0 20;");
                
                StringBuilder participants = new StringBuilder("  Split between: ");
                for (int i = 0; i < expense.getParticipants().size(); i++) {
                    participants.append(expense.getParticipants().get(i).getName());
                    if (i < expense.getParticipants().size() - 1) {
                        participants.append(", ");
                    }
                }
                Label participantsLabel = new Label(participants.toString());
                participantsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666; -fx-padding: 0 0 0 40;");
                
                expensesBox.getChildren().addAll(expenseLabel, participantsLabel);
            }
            
            Label totalLabel = new Label(String.format("Total: $%.2f", totalAmount));
            totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 0 0 20;");
            expensesBox.getChildren().add(totalLabel);
        }       
        
        poolDetailsContainer.getChildren().addAll( 
            participantsTitle, participantSection,
            expensesTitle, expensesBox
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

            // Save the updated pool using a workaround implementation
            updatePoolInFile(currentPool);
        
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
     * Updates a pool in the file by rewriting the entire pools list.
     * This is a workaround for FileHandler.updatePool method issues.
     * 
     * @param updatedPool the pool to update
     * @throws IOException if an I/O error occurs during file operations
     */
    private void updatePoolInFile(Pool updatedPool) throws IOException {
        List<Pool> allPools = FileHandler.loadPools();
        
        // Find and replace the pool with the same ID
        boolean found = false;
        for (int i = 0; i < allPools.size(); i++) {
            if (allPools.get(i).getId().equals(updatedPool.getId())) {
                allPools.set(i, updatedPool);
                found = true;
                break;
            }
        }
        
        // If pool wasn't found, add it as new (shouldn't happen in this use case)
        if (!found) {
            allPools.add(updatedPool);
        }
        
        // Clear the file and rewrite with all pools
        java.nio.file.Path filePath = java.nio.file.Path.of("data", "Active_pools.json");
        java.nio.file.Files.createDirectories(filePath.getParent());
        
        // Write empty array first to clear the file
        java.nio.file.Files.writeString(filePath, "[]", 
            java.nio.charset.StandardCharsets.UTF_8,
            java.nio.file.StandardOpenOption.CREATE, 
            java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        
        // Now add all pools one by one
        for (Pool pool : allPools) {
            FileHandler.savePool(pool);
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
    public void handleBackButton() {
        if (onNavigateBack != null) {
            onNavigateBack.run();
        }
    }
}