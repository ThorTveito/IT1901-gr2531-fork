package ui;

import javafx.scene.text.Text;
import java.util.*;
import core.Expense;
import core.Pool;
import core.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;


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
        removeBtn.setStyle("-fx-background-radius: 50; -fx-background-color: grey; -fx-text-fill: white;");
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

        clean();

    }
    
    // Button handlers for the pool 

    @FXML
    private void handleNewPoolButton() {
        main_screen.setVisible(false);
        main_screen.setDisable(true);

        new_pool_pane.setVisible(true);
        new_pool_pane.setDisable(false);

        clean();
    }

    @FXML
    private void handleBackButton() {
        new_pool_pane.setVisible(false);
        new_pool_pane.setDisable(true);
        main_screen.setVisible(true);
        main_screen.setDisable(false);

        clean();
        
    }

    @FXML
    private void clean() {
        poolNameField.clear();
        participants.clear();
        participantsList.getChildren().clear();
        expenses.clear();
        expensesList.getChildren().clear();
        paidByComboBox.getItems().clear();
    }


        // TODO: Persist
        // Persistence.save(pool);

    /* ##############################
     * 
     *          ACTIVE POOLS
     * 
     * ##############################
     */
  
     
    
}
