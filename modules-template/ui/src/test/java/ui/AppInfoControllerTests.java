package ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class AppInfoControllerTests {

    @BeforeAll
    static void initFx() throws Exception {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX startup timeout");
        } catch (IllegalStateException already) {
            // toolkit already running – ok
        }
    }

    @Test
    void handleBackButtonCallsCallback() throws Exception {
        AppInfoController controller = new AppInfoController();
        final boolean[] called = { false };
        controller.initialize(() -> called[0] = true);

        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> { controller.handleBackButton(); latch.countDown(); });
        if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX action timeout");

        assertTrue(called[0], "Back callback should be invoked");
    }
}
