package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.FileHandler;
import core.Pool;
import core.User;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for handling new pool creation logic.
 * Manages participants and the pool creation workflow.
 */
public class NewPoolController {
    
  
    private final List<User> participants = new ArrayList<>();
    
    // UI elements
    private TextField poolNameField;
    private TextField participantNameField;
    private VBox participantsList;
    
    // Navigation callback
    private Runnable onNavigateToMain;
    
    /**
     * Initializes the controller with UI elements and navigation callback.
     */

    public void initialize(TextField poolNameField, TextField participantNameField, VBox participantsList,
                          Runnable onNavigateToMain) {

        this.poolNameField = poolNameField;
        this.participantNameField = participantNameField;
        this.participantsList = participantsList;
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
        });
        
        row.getChildren().addAll(nameLabel, removeBtn);
        participantsList.getChildren().add(row);
    
        participantNameField.clear();
    }

    
    /**
     * Handles creating the pool with all participants.
     */
    public void handleCreatePool() {
        String poolName = poolNameField.getText().trim();
        if (poolName.isEmpty() || participants.isEmpty()) { // Checking the name
            System.err.println("Pool must have a name and at least one participant");
            return;
        }
        // Again we use the UUID class to make proper ID's. This might change.
        Pool pool = new Pool(UUID.randomUUID().toString(), poolName, participants);        // For checking that shit worked (terminal stuff)
        System.out.println("Created pool: " + pool.getName() + " with " +
                participants.size() + " participants.");
        System.out.println("Participants:");
        pool.getUsers().forEach(u -> System.out.println(" - " + u.getName()));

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
        participants.clear();
        participantsList.getChildren().clear();
    }
}
