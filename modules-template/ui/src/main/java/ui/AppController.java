package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

/**
 * Main AppController acts as a thin coordinator/router.
 * Delegates business logic to specialized controllers while managing FXML elements and navigation.
 */
public class AppController {
    // FXML elements
    // Main screen elements
    @FXML private AnchorPane main_screen;
    @FXML private Button active_pool_main;
    @FXML private Button pool_history_main;
    @FXML private Button new_pool_main;
    @FXML private Button app_info_main;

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
    @FXML private AnchorPane app_info_pane;
    @FXML private VBox poolsContainer;
    @FXML private Button activePoolsBackButton;

    // Elements for: pool_details_pane
    @FXML private AnchorPane pool_details_pane;
    @FXML private Label poolDetailsTitle;
    @FXML private VBox poolDetailsContainer;
    @FXML private Button poolDetailsBackButton;

    // Specialized controllers
    private NewPoolController newPoolController;
    private ActivePoolsController activePoolsController;
    private AppInfoController appInfoController;
    private PoolDetailsController poolDetailsController;

    /**
     * Initializes the controller after FXML loading.
     * Sets up specialized controllers and their dependencies.
     */
    @FXML
    private void initialize() {
        setupControllers();
    }

    /**
     * Sets up the specialized controllers with their dependencies.
     */
    private void setupControllers() {
        // Create and initialize NewPoolController
        newPoolController = new NewPoolController();
        newPoolController.initialize(
            poolNameField, participantNameField, participantsList,
            expenseNameField, expenseAmountField, paidByComboBox, expensesList,
            this::switchToMainScreen
        );

        // Create and initialize ActivePoolsController
        activePoolsController = new ActivePoolsController();
        activePoolsController.initialize(
            poolsContainer,
            this::switchToMainScreen,
            this::showPoolDetails
        );
        
        // Create and initialize PoolDetailsController
        poolDetailsController = new PoolDetailsController();
        poolDetailsController.initialize(
            poolDetailsTitle,
            poolDetailsContainer,
            this::switchToActivePoolsFromDetails
        );

        // Create and initialize AppInfoController
        appInfoController = new AppInfoController();
        appInfoController.initialize(this::switchToMainScreen);
    }

    /* #####################################
     * 
     *     NAVIGATION METHODS
     * 
     ##################################### */

    /**
     * Switches to the main screen.
     */
    private void switchToMainScreen() {
        switchToPane(main_screen);
    }

    /**
     * Switches to the new pool view and cleans the form.
     */
    private void switchToNewPoolView() {
        newPoolController.cleanForm();
        switchToPane(new_pool_pane);
    }

    /**
     * Switches to the active pools view and loads pools.
     */
    private void switchToActivePoolsView() {
        activePoolsController.loadAndDisplayActivePools();
        switchToPane(active_pools_pane);
    }

    /**
     * Switches to the app info view.
     */
    private void switchToAppInfoView() {
        switchToPane(app_info_pane);
    }

    /**
     * Shows pool details for the selected pool.
     */
    private void showPoolDetails(core.Pool pool) {
        poolDetailsController.setCurrentPool(pool);
        switchToPane(pool_details_pane);
    }

    /**
     * Switches back to active pools view from pool details.
     */
    private void switchToActivePoolsFromDetails() {
        switchToActivePoolsView();
    }

    /**
     * Generic method to switch between panes.
     */
    private void switchToPane(AnchorPane targetPane) {
        // Hide all panes
        main_screen.setVisible(false);
        main_screen.setDisable(true);
        new_pool_pane.setVisible(false);
        new_pool_pane.setDisable(true);
        active_pools_pane.setVisible(false);
        active_pools_pane.setDisable(true);
        app_info_pane.setVisible(false);
        app_info_pane.setDisable(true);
        pool_details_pane.setVisible(false);
        pool_details_pane.setDisable(true);
        
        // Show target pane
        targetPane.setVisible(true);
        targetPane.setDisable(false);
    }

    /* #####################################
     * 
     *     FXML EVENT HANDLERS (ROUTING)
     * 
     ##################################### */

    // Main screen navigation handlers
    @FXML
    private void handleNewPoolButton() {
        switchToNewPoolView();
    }

    @FXML
    private void handleActivePoolButton() {
        switchToActivePoolsView();
    }

    @FXML
    private void handleAppInfoButton() {
        switchToAppInfoView();
    }

    // New pool handlers - delegate to NewPoolController
    @FXML
    private void handleAddParticipant() {
        newPoolController.handleAddParticipant();
    }

    @FXML
    private void handleAddExpense() {
        newPoolController.handleAddExpense();
    }

    @FXML
    private void handleCreatePool() {
        newPoolController.handleCreatePool();
    }

    @FXML
    private void handleBackButton() {
        newPoolController.handleBackButton();
    }

    // Active pools handlers - delegate to ActivePoolsController
    @FXML
    private void handleActivePoolsBackButton() {
        activePoolsController.handleBackButton();
    }

    @FXML
    private void handleAppInfoBackButton() {
        appInfoController.handleBackButton();
    }
    // Pool details handlers
    @FXML
    private void handlePoolDetailsBackButton() {
        poolDetailsController.handleBackButton();
    }
}

