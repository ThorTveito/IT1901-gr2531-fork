package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.Pool;
import core.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import persistence.FileHandler;
import ui.services.NavigationService;

/**
 * Controller for handling new pool creation logic.
 * Manages participants and the pool creation workflow.
 */
public class NewPoolController {
    
    private final List<User> participants = new ArrayList<>();
    
    // FXML UI elements
    @FXML private TextField poolNameField;
    @FXML private TextField participantNameField;
    @FXML private VBox participantsList;
    @FXML private Button addParticipantButton;
    @FXML private Button createPoolButton;
    @FXML private Button backButton;
    @FXML private Label successLabel;
    
    // Navigation service
    private NavigationService navigationService;
    
    /**
     * Sets the navigation service for this controller.
     */
    public void setNavigationService(NavigationService navigationService) {
        this.navigationService = navigationService;
    }

    /**
     * JavaFX initialize hook.
     * Ensures success label is hidden and not managed by default.
     */
    @FXML
    private void initialize() {
        if (successLabel != null) {
            successLabel.setText("");
            successLabel.setVisible(false);
            successLabel.setManaged(false);
        }
    }

    
    /**
     * Handles adding a new participant to the pool.
     */
    @FXML
    private void handleAddParticipant() {  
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
    @FXML
    private void handleCreatePool() {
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
        // Show success feedback and stay on this view
        if (successLabel != null) {
            successLabel.setText("Created new pool!");
            successLabel.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
            successLabel.setVisible(true);
            successLabel.setManaged(true);
        }
    }
    
    /**
     * Handles the back button action.
     */
    @FXML
    private void handleBackButton() {
        cleanForm();
        navigationService.navigateTo(NavigationService.MAIN_VIEW);
    }
    
    /**
     * Cleans the form in new_pool_pane.
     * Clears all input fields and resets the participants list.
     */
    public void cleanForm() {
        poolNameField.clear();
        participantNameField.clear();
        participants.clear();
        participantsList.getChildren().clear();
    }
}
