/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */
package ui;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.stage.Stage;
import javafx.stage.Window;

public class AppControllerFxTest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        // Launch JavaFX Application class
        new App().start(stage);
    }

    @Test
    void testAppStartsAndShowsWindow() {
        WaitForAsyncUtils.waitForFxEvents();
        boolean anyShowing = Window.getWindows().stream().anyMatch(Window::isShowing);
        assertTrue(anyShowing, "Expected at least one JavaFX window to be showing");
    }
}
