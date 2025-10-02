package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.Expense;
import core.FileHandler;
import core.Pool;
import core.User;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Controller for handling all new pool creation logic.
 * Manages participants, expenses, and the pool creation workflow.
 */
public class NewPoolController {
    
  
    private final List<User> participants = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    
    // UI elements
    private TextField poolNameField;
    private TextField participantNameField;
    private VBox participantsList;
    private TextField expenseNameField;
    private TextField expenseAmountField;
    private ComboBox<String> paidByComboBox;
    private VBox expensesList;
    
    // Navigation callback
    private Runnable onNavigateToMain;
    
    /**
     * Initializes the controller with UI elements and navigation callback.
     */
    public void initialize(TextField poolNameField, TextField participantNameField, VBox participantsList,
                          TextField expenseNameField, TextField expenseAmountField, 
                          ComboBox<String> paidByComboBox, VBox expensesList, Runnable onNavigateToMain) {
        this.poolNameField = poolNameField;
        this.participantNameField = participantNameField;
        this.participantsList = participantsList;
        this.expenseNameField = expenseNameField;
        this.expenseAmountField = expenseAmountField;
        this.paidByComboBox = paidByComboBox;
        this.expensesList = expensesList;
        this.onNavigateToMain = onNavigateToMain;
    }
    
    /**
     * Handles adding a new participant to the pool.
     */
    public void handleAddParticipant() {  
        String name = participantNameField.getText().trim();
        if (name.isEmpty()) return;

        User newUser = new User(UUID.randomUUID().toString(), name);
        participants.add(newUser);

        // Update UI
        HBox row = new HBox(10);
        Label nameLabel = new Label(name);
        Button removeBtn = new Button("-");

        // Remove button
        removeBtn.setStyle("-fx-background-radius: 50; -fx-background-color: grey; -fx-text-fill: white; -fx-cursor: hand");
        removeBtn.setOnAction(e -> { 
            participants.remove(newUser);
            participantsList.getChildren().remove(row);
            paidByComboBox.getItems().remove(name);
        });
        
        row.getChildren().addAll(nameLabel, removeBtn);
        participantsList.getChildren().add(row);
        paidByComboBox.getItems().add(name);
    
        participantNameField.clear();
    }

    /**
     * Handles adding a new expense to the pool.
     */
    public void handleAddExpense() {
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
    
    /**
     * Handles creating the pool with all participants and expenses.
     */
    public void handleCreatePool() {
        String poolName = poolNameField.getText().trim();
        if (poolName.isEmpty() || participants.isEmpty()) { // Checking the name
            System.err.println("Pool must have a name and at least one participant");
            return;
        }
        // Again we use the UUID class to make proper ID's. This might change.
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

        cleanForm();
        onNavigateToMain.run();
    }
    
    /**
     * Handles the back button action.
     */
    public void handleBackButton() {
        cleanForm();
        onNavigateToMain.run();
    }
    
    /**
     * Cleans the form in new_pool_pane.
     */
    public void cleanForm() {
        poolNameField.clear();
        expenseAmountField.clear();
        expenseNameField.clear();
        participants.clear();
        participantsList.getChildren().clear();
        expenses.clear();
        expensesList.getChildren().clear();
        paidByComboBox.getItems().clear();
    }
}
