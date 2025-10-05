package ui;

/**
 * Controller for the App Info pane.
 * Handles app info related functionality and navigation back to main screen.
 * This controller works with the app_info_pane that's embedded in the main FXML.
 */
public class AppInfoController {
    
    // Callback for navigation back to main screen
    private Runnable backToMainCallback;
    
    /**
     * Initializes the controller with the back navigation callback.
     * @param backToMainCallback callback to return to main screen
     */
    public void initialize(Runnable backToMainCallback) {
        this.backToMainCallback = backToMainCallback;
    }
    
    /**
     * Handles the back button functionality - returns to main screen.
     * This method is called by the main AppController when the back button is pressed.
     */
    public void handleBackButton() {
        if (backToMainCallback != null) {
            backToMainCallback.run();
        }
    }
}