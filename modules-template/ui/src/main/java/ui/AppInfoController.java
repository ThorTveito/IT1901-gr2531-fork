package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ui.services.NavigationService;

/**
 * Controller for the App Info view.
 * Handles app info related functionality and navigation back to main screen.
 */
public class AppInfoController {
    
    // FXML UI elements
    @FXML private Button backButton;
    
    // Navigation service
    private NavigationService navigationService;
    
    /**
     * Sets the navigation service for this controller.
     */
    public void setNavigationService(NavigationService navigationService) {
        this.navigationService = navigationService;
    }
    
    /**
     * Handles the back button functionality - returns to main screen.
     */
    @FXML
    private void handleBackButton() {
        navigationService.navigateTo(NavigationService.MAIN_VIEW);
    }
}