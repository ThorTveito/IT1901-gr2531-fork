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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;



public class AppController {
    // FXML elements
    // Main screen elements
    @FXML private AnchorPane main_screen;
    @FXML private Button active_pool_main;
    @FXML private Button pool_history_main;
    @FXML private Button new_pool_main;

    // Elements for: new_pool_pane
    @FXML private AnchorPane new_pool_pane;
    @FXML private TextField poolNameField;
    @FXML private TextField participantNameField;
    @FXML private VBox participantsList;
    @FXML private TextField expenseNameField;
    @FXML private TextField expenseAmountField;
    @FXML private ComboBox<String> paidByComboBox;
    @FXML private VBox expensesList;
    @FXML private Button addParticipantButton;
    @FXML private Button addExpenseButton;
    @FXML private Button createPoolButton;
    @FXML private Button backButton;


    // Elements for: active_pools_pane
    @FXML private AnchorPane active_pools_pane;
    @FXML private ScrollPane poolsScrollPane;
    @FXML private VBox poolsContainer;
    @FXML private Button activePoolsBackButton;


    /* #####################################
     * 
     *          NEW POOL LOGIC
     * 
     ##################################### */ 

    // List over participants and expenses
    private final List<User> participants = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();

    // Add participants    
    @FXML
    private void handleAddParticipant() {  
        String name = participantNameField.getText().trim();
        if (name.isEmpty()) return; // Should not be possible to continue without a name

        User newUser = new User(UUID.randomUUID().toString(), name); // Using UUID to get actual usable ID's for everything - at least for now!
        participants.add(newUser);

        // Update UI (we want to see who we added under the textField)
        HBox row = new HBox(10);
        Label nameLabel = new Label(name);
        Button removeBtn = new Button("-");
        // We have a remove button so that you can easily remove the participants if you did something wrong.
        removeBtn.setStyle("-fx-background-radius: 50; -fx-background-color: grey; -fx-text-fill: white; -fx-cursor: hand");
        removeBtn.setOnAction(e -> { // Removes the participants from the interface as well as the participants list.
            participants.remove(newUser);
            participantsList.getChildren().remove(row);
            paidByComboBox.getItems().remove(name);
        });
        // Added newest Participant to the HBox (where we show the participants)
        row.getChildren().addAll(nameLabel, removeBtn);
        participantsList.getChildren().add(row);
        // We also add them to the drop down choice thing for who paid
        paidByComboBox.getItems().add(name);
    
        participantNameField.clear();
    }

    // Add expenses to the pool
    @FXML
    private void handleAddExpense() {
        String name = expenseNameField.getText().trim();
        String amountStr = expenseAmountField.getText().trim();
        String paidByName = paidByComboBox.getValue();
        // Making sure we have all the needed info
        if (name.isEmpty() || amountStr.isEmpty() || paidByName == null) return;

        try { // Parsing the stuff in the amount field could crash the app so we use try except here
            double amount = Double.parseDouble(amountStr);
            User paidBy = participants.stream()
                    .filter(u -> u.getName().equals(paidByName))
                    .findFirst()
                    .orElse(null); // We "fetch" the user who paid from the drop down

            if (paidBy == null) return;  // if paidBy == null, we didnt find the user from the dropDown in the participant list. Should not happen but IF it does we just stop it here.

            Expense expense = new Expense(
                    UUID.randomUUID().toString(), name, amount, paidBy, new ArrayList<>(participants) // so far in the app everyone splits everything equally. More logic later <3   
            );
            System.out.println(expense);
            expenses.add(expense);

            // Like with the participants we want to have a visual representation of the expenses before we create the pool
            HBox row = new HBox(10);
            row.setStyle("-fx-alignment: CENTER_LEFT;");
            Text expenseText = new Text(name + " - $" + amount + " (paid by " + paidByName + ")");
            row.getChildren().add(expenseText);
            expensesList.getChildren().add(row);

            // TODO: Make a remove button here aswell, just like the one with the names above

            expenseNameField.clear();
            expenseAmountField.clear();
        } catch (NumberFormatException e) {
            System.err.println("Invalid amount: " + amountStr);
        }
    }
    // We use the two lists from above to make the new pool object.
    @FXML
    private void handleCreatePool() {
        String poolName = poolNameField.getText().trim();
        if (poolName.isEmpty() || participants.isEmpty()) { // Checking the name
            System.err.println("Pool must have a name and at least one participant");
            return;
        }
        // Again we use the UUID class to make proper ID's. This mifht change.
        Pool pool = new Pool(UUID.randomUUID().toString(), poolName, participants);
        for (Expense exp : expenses) { // We add every initial expense to the new pool
            pool.addExpense(exp);
        }

        // For checking that shit worked (terminal stuff)
        System.out.println("Created pool: " + pool.getName() + " with " +
                participants.size() + " participants and " + expenses.size() + " expenses.");
        System.out.println("Participants:");
        pool.getUsers().forEach(u -> System.out.println(" - " + u.getName()));
        System.out.println("Expenses:");
        pool.getExpenses().forEach(e ->
                System.out.println(" - " + e.getName() + ": $" + e.getAmount() + " (paid by " + e.getPaidBy().getName() + ")")
        );

        try {
            FileHandler.savePool(pool); // append this new pool to Active_pools.txt
            System.out.println("Saved pool to Active_pools.txt");  // For the terminal (just to see it works)
        } catch (IOException exception) {
            System.err.println("Failed to save pool: " + exception.getMessage());
            exception.printStackTrace();
        }

        clean();

    }
    
    /* ##############################
     * 
     *     NAVIGATION HANDLERS
     * 
     * ##############################
     */

    @FXML
    private void handleNewPoolButton() {
        switchToPane(new_pool_pane);
        clean(); //prob pointless
    }

    @FXML
    private void handleActivePoolButton() {
        switchToPane(active_pools_pane);
        loadAndDisplayActivePools(); // when we enter the active_pools_pane we want to load all saved pools
    }

    @FXML
    private void handleBackButton() {
        switchToPane(main_screen);
        clean();
    }
    
    @FXML
    private void handleActivePoolsBackButton() {
        switchToPane(main_screen);
    }
    // A collective method to switch between panes so that we dont have to repeat it above again and again
    private void switchToPane(AnchorPane targetPane) {
        // Hide all panes
        main_screen.setVisible(false);
        main_screen.setDisable(true);
        new_pool_pane.setVisible(false);
        new_pool_pane.setDisable(true);
        active_pools_pane.setVisible(false);
        active_pools_pane.setDisable(true);
        
        // Show target pane
        targetPane.setVisible(true);
        targetPane.setDisable(false);
    }
    
    @FXML // cleans the form in new_pool_pane
    private void clean() {
        poolNameField.clear();
        expenseAmountField.clear();
        expenseNameField.clear();
        participants.clear();
        participantsList.getChildren().clear();
        expenses.clear();
        expensesList.getChildren().clear();
        paidByComboBox.getItems().clear();
    }


    /* ##############################
     * 
     *          ACTIVE POOLS
     * 
     * ##############################
     */

    // This should always be called when we enter the active_pools_pane. It loads in all saved pools
    private void loadAndDisplayActivePools() {
        try {
            List<Pool> allPools = FileHandler.loadPools();
            // Filter to show only active pools
            List<Pool> activePools = allPools.stream()
                .filter(Pool::isIsActive)
                .toList();
            displayPools(activePools); // Calls in another method to display the pools nicely 
        } catch (IOException e) {
            System.err.println("Error loading pools: " + e.getMessage());
        }
    }
    
    // As stated above ^^ this takes the list of saved pools and displays them in a scrollable pane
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
    // Here we define the pool card, which as explained above is just a box with info about the pool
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
        
        return card;
    }
}

