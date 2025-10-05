package ui;

import javafx.fxml.FXML;
import ui.services.NavigationService;

/**
 * Controller for the main menu view.
 * Handles navigation to different sections of the application.
 */
public class MainViewController {
    
    private NavigationService navigationService;
    
    /**
     * Sets the navigation service for this controller.
     * @param navigationService the navigation service to set
     */
    public void setNavigationService(NavigationService navigationService) {
        if (navigationService == null) {
            throw new IllegalArgumentException("Navigation service cannot be null");
        }
        this.navigationService = navigationService;
    }
    
    /**
     * Handles navigation to create new pool view.
     */
    @FXML
    private void handleNewPoolButton() {
        navigationService.navigateTo(NavigationService.NEW_POOL_VIEW);
    }
    
    /**
     * Handles navigation to active pools view.
     */
    @FXML
    private void handleActivePoolButton() {
        navigationService.navigateTo(NavigationService.ACTIVE_POOLS_VIEW);
    }
    
    /**
     * Handles navigation to app info view.
     */
    @FXML
    private void handleAppInfoButton() {
        navigationService.navigateTo(NavigationService.APP_INFO_VIEW);
    }
    
    /**
     * Handles navigation to pool history view (placeholder for future implementation).
     */
    @FXML
    private void handlePoolHistoryButton() {
        // TODO: Implement pool history functionality
        System.out.println("Pool History functionality not yet implemented");
    }
}