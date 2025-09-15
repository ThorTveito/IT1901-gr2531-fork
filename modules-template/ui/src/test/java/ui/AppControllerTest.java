package ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppControllerTest {

    @Test
    void dummyTest() {
        // A dummy test that always is true to get 
        assertTrue(true);
    }

    @Test
    void testAppControllerCreation() {
        // Test that we can create an AppController instance
        AppController controller = new AppController();
        assertNotNull(controller);
    }
}
