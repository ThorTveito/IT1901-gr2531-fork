package ui.services;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import core.Pool;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.ActivePoolsController;
import ui.AppInfoController;
import ui.MainViewController;
import ui.NewPoolController;
import ui.PoolDetailsController;
import ui.PoolHistoryController;
import ui.services.api.PoolClient;
import ui.services.api.RestPoolClient;

/**
 * Service for managing navigation and view transitions in the Payback app.
 *
 * <p>Handles loading FXML files, initializing controllers, injecting dependencies,
 * and passing data between views. Implements a singleton pattern for consistent navigation.
 */
public class NavigationService {
    
    private static NavigationService instance;
    private Stage primaryStage;
    private Scene scene;
    private Map<String, Parent> loadedViews = new HashMap<>();
    private Map<String, Object> loadedControllers = new HashMap<>();
    
    // API Configuration
    private static final String apiBaseUrl = "http://localhost:8080";
    private final PoolClient poolClient = new RestPoolClient(apiBaseUrl);

    // View constants
    public static final String MAIN_VIEW = "MainView";
    public static final String NEW_POOL_VIEW = "NewPoolView";
    public static final String ACTIVE_POOLS_VIEW = "ActivePoolsView";
    public static final String POOL_DETAILS_VIEW = "PoolDetailsView";
    public static final String APP_INFO_VIEW = "AppInfoView";

    public static final String POOL_HISTORY_VIEW = "PoolHistoryView";
    
    private NavigationService() {}
    
    /**
     * Returns the singleton instance of the NavigationService.
     *
     * @return the singleton NavigationService instance
     */
    public static synchronized NavigationService getInstance() {
        if (instance == null) {
            instance = new NavigationService();
        }
        return instance;
    }
    
    /**
     * Initializes the navigation service with the primary stage.
     * Sets up the main scene if not already present and sets the application title.
     *
     * @param primaryStage the primary JavaFX stage for the application
     */
    public void initialize(Stage primaryStage) {
        this.primaryStage = primaryStage;
        // Use existing scene if available, otherwise create new one
        if (primaryStage.getScene() != null) {
            this.scene = primaryStage.getScene();
        } else {
            this.scene = new Scene(new javafx.scene.layout.VBox(), 700, 700);
            primaryStage.setScene(scene);
        }
        primaryStage.setTitle("Payback");
    }
    
    /**
     * Navigates to the specified view by name.
     *
     * @param viewName the name of the view to navigate to
     */
    public void navigateTo(String viewName) {
        navigateTo(viewName, null);
    }
    
    /**
     * Navigates to the specified view by name, optionally passing data to the controller.
     *
     * @param viewName the name of the view to navigate to
     * @param data     optional data to pass to the view's controller
     */
    public void navigateTo(String viewName, Object data) {
        try {
            Parent view = getView(viewName);
            Object controller = loadedControllers.get(viewName);
          
            setupControllerWithData(viewName, controller, data);
            
            // Only set root if scene is available (not during testing without initialization)
            if (scene != null) {
                scene.setRoot(view);
            }
            
        } catch (IOException e) {
            System.err.println("Error navigating to view: " + viewName);
            e.printStackTrace();
        }
    }
    
    /**
     * Gets or loads a view.
     */
    private Parent getView(String viewName) throws IOException {
        // Always reload views to avoid "already set as root of another scene" error
        // This ensures each navigation gets a fresh copy of the view
        loadView(viewName);
        return loadedViews.get(viewName);
    }
    
    /**
     * Loads a view and its controller.
     */
    private void loadView(String viewName) throws IOException {
        String fxmlPath = "/ui/views/" + viewName + ".fxml";
        var url = getClass().getResource(fxmlPath); // gives a clear error if the FXML is missing 
        if (url == null) {
            throw new IOException("FXML not found on classpath: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(url);
        Parent view = loader.load();
        Object controller = loader.getController();
      
        initializeController(viewName, controller);
        
        loadedViews.put(viewName, view);
        loadedControllers.put(viewName, controller);
    }
    
    /**
     * Initializes a controller with the navigation service.
     */
    private void initializeController(String viewName, Object controller) {
        switch (viewName) {
            case MAIN_VIEW:
                if (controller instanceof MainViewController) {
                    ((MainViewController) controller).setNavigationService(this);
                }
                break;
            case NEW_POOL_VIEW:
                if (controller instanceof NewPoolController c) {
                    c.setNavigationService(this);
                    c.setPoolClient(poolClient);
                }
                break;
            case ACTIVE_POOLS_VIEW:
                if (controller instanceof ActivePoolsController c) {
                    c.setNavigationService(this);
                    c.setPoolClient(poolClient);
                }
                break;
            case POOL_DETAILS_VIEW:
                if (controller instanceof PoolDetailsController c) {
                    c.setNavigationService(this);
                    c.setPoolClient(new ui.services.api.RestPoolClient(apiBaseUrl));
                }
                break;
            case APP_INFO_VIEW:
                if (controller instanceof AppInfoController) {
                    ((AppInfoController) controller).setNavigationService(this);
                }
                break;
            case POOL_HISTORY_VIEW:
                if (controller instanceof PoolHistoryController c) {
                    c.setNavigationService(this);
                    c.setPoolClient(new ui.services.api.RestPoolClient(apiBaseUrl));
                }
                break;
            default:
                // Unknown view name - no initialization needed
                System.err.println("Warning: Unknown view name for controller initialization: " 
                                    + viewName);
                break;
        }
    }
    
    /**
     * Sets up controller with specific data.
     */
    private void setupControllerWithData(String viewName, Object controller, Object data) {
        switch (viewName) {
            case POOL_DETAILS_VIEW:
                if (controller instanceof PoolDetailsController && data instanceof Pool) {
                    ((PoolDetailsController) controller).setCurrentPool((Pool) data);
                }
                break;
            case ACTIVE_POOLS_VIEW:
                if (controller instanceof ActivePoolsController) {
                    ((ActivePoolsController) controller).loadAndDisplayActivePools();
                }
                break;
            case NEW_POOL_VIEW:
                if (controller instanceof NewPoolController) {
                    ((NewPoolController) controller).cleanForm();
                }
                break;
            case POOL_HISTORY_VIEW:
                if (controller instanceof PoolHistoryController) {
                    ((PoolHistoryController) controller).loadAndDisplayHistory();
                }
                break;
            default:
                break;
        }
    }
    
    /**
     * Returns the primary JavaFX stage used by the navigation service.
     *
     * @return the primary Stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }
}