package ui;

import java.io.IOException;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.services.NavigationService;

/**
 * JavaFX App.
 */
public class App extends Application {

  @Override
  public void start(Stage stage) throws IOException {
    NavigationService navigationService = NavigationService.getInstance();
    navigationService.initialize(stage);
    navigationService.navigateTo(NavigationService.MAIN_VIEW);
    stage.show();
  }

  /**
   * Entrypoint to Launch application.
   *
   * @param args application parameters
   */
  public static void main(String[] args) {
    launch(args);
  }
}