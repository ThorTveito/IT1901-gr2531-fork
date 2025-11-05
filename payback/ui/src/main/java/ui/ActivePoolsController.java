package ui;

import java.io.IOException;
import java.util.List;

import core.Expense;
import core.Pool;
import core.User;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import ui.services.NavigationService;
import ui.services.api.PoolClient;

/**
 * Controller for handling active pools display and management.
 * Manages loading pools from file and creating UI representations.
 */
public class ActivePoolsController {
    
    // FXML UI elements
    @FXML private VBox poolsContainer;
    @FXML private ScrollPane poolsScrollPane;
    @FXML private Button backButton;
    
    // Navigation service
    private NavigationService navigationService;
    private PoolClient poolClient;

    /**
     * Sets the navigation service for this controller.
     */
    public void setNavigationService(NavigationService navigationService) {
        this.navigationService = navigationService;
    }

    /**
     * Loads and displays all active pools from the file.
     */
    public void loadAndDisplayActivePools() {
        try{    
            if (poolClient == null) {
                System.err.println("PoolClient not injected — cannot load pools.");
                return;
            }
            List<Pool> allPools = poolClient.getPools();  // ✅ REST call            
            List<Pool> activePools = allPools.stream()
                    .filter(Pool::isActive)
                    .toList();
            displayPools(activePools);
        } catch (IOException e) {
            System.err.println("Error loading pools: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Loading pools interrupted: " + e.getMessage());
        }
    }

    public void setPoolClient(PoolClient poolClient) {
        this.poolClient = poolClient;
    }

    /**
     * Displays the given list of pools in the UI container.
     */
    private void displayPools(List<Pool> pools) {
        poolsContainer.getChildren().clear(); 
        
        if (pools.isEmpty()) {
            Label noPoolsLabel = new Label("No active pools found. Create your first pool!");
            noPoolsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: grey;");
            VBox emptyContainer = new VBox(noPoolsLabel); 
            emptyContainer.setAlignment(Pos.CENTER);
            emptyContainer.setPadding(new Insets(50)); 
            poolsContainer.getChildren().add(emptyContainer);
            return;
        }
        
        for (Pool pool : pools) {
            VBox poolCard = createPoolCard(pool); 
            poolsContainer.getChildren().add(poolCard);
        }
    }
    
    /**
     * Creates a visual card representation of a pool.
     */
    private VBox createPoolCard(Pool pool) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; " 
                    + "-fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; " 
                    + "-fx-padding: 15;");
        card.setPrefWidth(300);
        card.setMaxWidth(300);
        
        Label poolName = new Label(pool.getName());
        poolName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // PARTICIPANTS: Add a list of all the participants using sb.
        StringBuilder participantsText = new StringBuilder("Participants: ");
        List<User> users = pool.getUsers(); // We go through every user linked to the pool and add them to the string.
        for (int i = 0; i < users.size(); i++) {
            participantsText.append(users.get(i).getName());
            if (i < users.size() - 1) {
               participantsText.append(", "); 
            } 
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
        
        
        // Now that we have made these 4 elements with information about the pool, we will add them to the card
        card.getChildren().addAll(poolName, participants, expensesSummary, expensesDetails);
        
        // NICE EXTRA: Hover effect to elevate this thing
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle() + "; -fx-background-color: #e8e8e8;"));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace("; -fx-background-color: #e8e8e8;", "")));
        
        // CLICK FUNCTIONALITY: Make the card clickable to show pool details
        card.setOnMouseClicked(e -> {
            navigationService.navigateTo(NavigationService.POOL_DETAILS_VIEW, pool);
        });
        
        // Add cursor pointer to indicate clickability
        card.setStyle(card.getStyle() + "; -fx-cursor: hand;");
        
        return card;
    }
    
    /**
     * Handles the back button action.
     */
    @FXML
    private void handleBackButton() {
        navigationService.navigateTo(NavigationService.MAIN_VIEW);
    }
}
