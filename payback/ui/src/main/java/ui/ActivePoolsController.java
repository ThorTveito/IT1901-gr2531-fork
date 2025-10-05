package ui;

import java.io.IOException;
import java.util.List;

import core.Expense;
import core.FileHandler;
import core.Pool;
import core.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Controller for handling active pools display and management.
 * Manages loading pools from file and creating UI representations.
 */
public class ActivePoolsController {
    
    // UI elements
    private VBox poolsContainer;
    
    // Navigation callbacks
    private Runnable onNavigateToMain;
    private java.util.function.Consumer<Pool> onPoolSelected;
    
    /**
     * Initializes the controller with UI elements and navigation callbacks.
     */
    public void initialize(VBox poolsContainer, Runnable onNavigateToMain, 
                          java.util.function.Consumer<Pool> onPoolSelected) {
        this.poolsContainer = poolsContainer;
        this.onNavigateToMain = onNavigateToMain;
        this.onPoolSelected = onPoolSelected;
    }

    /**
     * Loads and displays all active pools from the file.
     */
    public void loadAndDisplayActivePools() {
        try {
            List<Pool> allPools = FileHandler.loadPools();
            // Filter to show only active pools
            List<Pool> activePools = allPools.stream()
                .filter(pool -> pool.isIsActive())
                .toList();
            displayPools(activePools); // Calls in another method to display the pools nicely 
        } catch (IOException e) {
            System.err.println("Error loading pools: " + e.getMessage());
        }
    }
    
    /**
     * Displays the given list of pools in the UI container.
     */
    private void displayPools(List<Pool> pools) {
        poolsContainer.getChildren().clear(); // start fresh
        
        if (pools.isEmpty()) { // Check if there are any pools to show
            Label noPoolsLabel = new Label("No active pools found. Create your first pool!");
            noPoolsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: grey;");
            VBox emptyContainer = new VBox(noPoolsLabel); // just some styling magic
            emptyContainer.setAlignment(Pos.CENTER);
            emptyContainer.setPadding(new Insets(50)); // makes it centered (height-wise)
            poolsContainer.getChildren().add(emptyContainer);
            return;
        }
        // We only get this far if there are saved pools. 
        for (Pool pool : pools) {
            VBox poolCard = createPoolCard(pool); // the "poolCard" is a box with all the info we need about the given pool
            poolsContainer.getChildren().add(poolCard); // add the box to the scrollable container
        }
    }
    
    /**
     * Creates a visual card representation of a pool.
     */
    private VBox createPoolCard(Pool pool) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; " +
                     "-fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; " +
                     "-fx-padding: 15;");
        card.setPrefWidth(300);
        card.setMaxWidth(300);
        
        Label poolName = new Label(pool.getName());
        poolName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // PARTICIPANTS: Add a list of all the participants using sb.
        StringBuilder participantsText = new StringBuilder("Participants: ");
        List<User> users = pool.getUsers(); // We go through every user linked to the pool and add them to the string.
        for (int i = 0; i < users.size(); i++) {
            participantsText.append(users.get(i).getName());
            if (i < users.size() - 1) participantsText.append(", ");
        }
        Label participants = new Label(participantsText.toString());
        participants.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        participants.setWrapText(true);
        
        // EXPENSES
        // First we make a total expense summary (nice number to have)
        List<Expense> expenses = pool.getExpenses();
        double totalAmount = expenses.stream().mapToDouble(Expense::getAmount).sum(); // using stream we find the sum of the amount-field of all expenses
        Label expensesSummary = new Label(String.format("Expenses: %d items, Total: $%.2f", expenses.size(), totalAmount));
        expensesSummary.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");
        
        // Now for the more detailed expense list
        VBox expensesDetails = new VBox(5);
        for (Expense expense : expenses) {
            Label expenseLabel = new Label(String.format("• %s: $%.2f (paid by %s)", 
                                        expense.getName(), expense.getAmount(), 
                                        expense.getPaidBy().getName()));
            expenseLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #888888;");
            expensesDetails.getChildren().add(expenseLabel);
        }
        
        // TODO: Add a parameter to limit how many expenses we show. When we can click the pools later we should be able to see all expenses,but to make the scrollable pane better there should be a limit (f.eks. 3)
        
        // Now that we have made these 4 elements with information about the pool, we will add them to the card
        card.getChildren().addAll(poolName, participants, expensesSummary, expensesDetails);
        
        // NICE EXTRA: Hover effect to elevate this thing
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle() + "; -fx-background-color: #e8e8e8;"));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace("; -fx-background-color: #e8e8e8;", "")));
        
        // CLICK FUNCTIONALITY: Make the card clickable to show pool details
        card.setOnMouseClicked(e -> {
            if (onPoolSelected != null) {
                onPoolSelected.accept(pool);
            }
        });
        
        // Add cursor pointer to indicate clickability
        card.setStyle(card.getStyle() + "; -fx-cursor: hand;");
        
        return card;
    }
    
    /**
     * Handles the back button action.
     */
    public void handleBackButton() {
        onNavigateToMain.run();
    }
}
