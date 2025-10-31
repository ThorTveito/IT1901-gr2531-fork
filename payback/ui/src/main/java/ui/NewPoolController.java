package ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import core.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import ui.services.NavigationService;
import ui.services.api.PoolClient;

/**
 * Controller for the "Create New Pool" view in the Payback app.
 *
 * <p>Handles user input for pool name and participants, manages the participant list,
 * and communicates with the backend via a {@link ui.services.api.PoolClient} to create new pools.
 * Supports form clearing, navigation, and success feedback.
 */
public class NewPoolController {

    private final List<User> participants = new ArrayList<>();

    @FXML private TextField poolNameField;
    @FXML private TextField participantNameField;
    @FXML private VBox participantsList;
    @FXML private Button addParticipantButton;
    @FXML private Button createPoolButton;
    @FXML private Button backButton;
    @FXML private Label successLabel;

    private NavigationService navigationService;
    private PoolClient poolClient;

    /**
     * Sets the navigation service for this controller.
     *
     * @param navigationService the navigation service instance
     */
    public void setNavigationService(NavigationService navigationService) {
        this.navigationService = navigationService;
    }

    /**
     * Sets the pool client used to communicate with the backend.
     *
     * @param poolClient the pool client instance
     */
    public void setPoolClient(PoolClient poolClient) {
        this.poolClient = poolClient;
    }

    /**
     * Initializes the controller after FXML loading.
     * Clears and hides the success label if present.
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
     * Handles the action of adding a participant to the pool.
     * Adds the participant to the list and updates the UI.
     */
    @FXML
    private void handleAddParticipant() {
        String name = participantNameField.getText().trim();
        if (name.isEmpty()) {
            return;
        }

        User newUser = new User(UUID.randomUUID().toString(), name);
        participants.add(newUser);

        HBox row = new HBox(10);
        Label nameLabel = new Label(name);
        Button removeBtn = new Button("-");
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
     * Handles the action of creating a new pool.
     * Validates input, sends the create request to the backend, and shows feedback.
     */
    @FXML
    private void handleCreatePool() {
        String poolName = poolNameField.getText().trim();
        if (poolName.isEmpty() || participants.isEmpty()) {
            System.err.println("Pool must have a name and at least one participant");
            return;
        }

        try {
            List<String> participantNames = participants.stream()
                    .map(User::getName)
                    .toList();

            poolClient.createPool(poolName, participantNames);


            System.out.println("Created pool via server: "
                + poolName
                + " with "
                + participants.size() + " participants.");

            cleanForm();

            if (successLabel != null) {
                successLabel.setText("Created new pool!");
                successLabel.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
                successLabel.setVisible(true);
                successLabel.setManaged(true);
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println("Failed to create pool via server: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Handles the action of the back button.
     * Clears the form and navigates back to the main view.
     */
    @FXML
    private void handleBackButton() {
        cleanForm();
        navigationService.navigateTo(NavigationService.MAIN_VIEW);
    }

    /**
     * Clears all form fields and participant list in the UI.
     */
    public void cleanForm() {
        poolNameField.clear();
        participantNameField.clear();
        participants.clear();
        participantsList.getChildren().clear();
    }
}
