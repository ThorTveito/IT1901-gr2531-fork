package ui;

import core.Expense;
import core.Pool;
import core.User;
import javafx.scene.control.Label;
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
    
    /**
     * Initializes the controller with UI elements and navigation callback.
     */
    public void initialize(Label poolTitleLabel, VBox poolDetailsContainer, Runnable onNavigateBack) {
        this.poolTitleLabel = poolTitleLabel;
        this.poolDetailsContainer = poolDetailsContainer;
        this.onNavigateBack = onNavigateBack;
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
        
        // Participants
        VBox participantsBox = new VBox(5);
        for (User user : currentPool.getUsers()) {
            Label userLabel = new Label("• " + user.getName());
            userLabel.setStyle("-fx-font-size: 14px; -fx-padding: 0 0 0 20;");
            participantsBox.getChildren().add(userLabel);
        }
        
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
            participantsTitle, participantsBox,
            expensesTitle, expensesBox
        );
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