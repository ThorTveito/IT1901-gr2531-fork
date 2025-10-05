package ui;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import core.Pool;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Targeted tests for AppController navigation and delegation.
 * Uses ApplicationTest to initialize the JavaFX toolkit so nodes can be created safely.
 */
public class AppControllerUnitTest extends ApplicationTest {

    private AppController controller;

    @Override
    public void start(Stage stage) {
        // Initialize controller and JavaFX nodes on the JavaFX thread
        controller = new AppController();

        try {
            // Create panes and UI elements
            AnchorPane main = new AnchorPane();
            AnchorPane newPool = new AnchorPane();
            AnchorPane activePools = new AnchorPane();
            AnchorPane appInfo = new AnchorPane();
            AnchorPane details = new AnchorPane();

            TextField poolName = new TextField();
            TextField participantName = new TextField();
            VBox participantsList = new VBox();

            VBox poolsContainer = new VBox();
            Label poolDetailsTitle = new Label();
            VBox poolDetailsContainer = new VBox();

            // Inject nodes into private fields
            setField(controller, "main_screen", main);
            setField(controller, "new_pool_pane", newPool);
            setField(controller, "active_pools_pane", activePools);
            setField(controller, "app_info_pane", appInfo);
            setField(controller, "pool_details_pane", details);

            setField(controller, "poolNameField", poolName);
            setField(controller, "participantNameField", participantName);
            setField(controller, "participantsList", participantsList);

            setField(controller, "poolsContainer", poolsContainer);
            setField(controller, "poolDetailsTitle", poolDetailsTitle);
            setField(controller, "poolDetailsContainer", poolDetailsContainer);

            // Inject stub controllers that record calls
            setField(controller, "newPoolController", new TestNewPoolController());
            setField(controller, "activePoolsController", new TestActivePoolsController());
            setField(controller, "appInfoController", new TestAppInfoController());
            setField(controller, "poolDetailsController", new TestPoolDetailsController());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Helper: reflection set private field
    private void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    // Helper: reflection invoke private method with no args
    private void invokeNoArg(String methodName) throws Exception {
        Method m = controller.getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        m.invoke(controller);
        WaitForAsyncUtils.waitForFxEvents();
    }

    // Helper: reflection invoke private method with one arg
    private void invokeOneArg(String methodName, Class<?> param, Object arg) throws Exception {
        Method m = controller.getClass().getDeclaredMethod(methodName, param);
        m.setAccessible(true);
        m.invoke(controller, arg);
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void testHandleNewPoolButton_switchesPaneAndCleansForm() throws Exception {
        TestNewPoolController npc = (TestNewPoolController) getField(controller, "newPoolController");
        AnchorPane newPoolPane = (AnchorPane) getField(controller, "new_pool_pane");

        // Ensure initially hidden
        newPoolPane.setVisible(false);

        // Call handler
        invokeNoArg("handleNewPoolButton");

        assertTrue(newPoolPane.isVisible(), "new_pool_pane should be visible after pressing new pool button");
        assertTrue(npc.cleanFormCalled, "NewPoolController.cleanForm should be called when switching to new pool view");
    }

    @Test
    void testHandleActivePoolButton_loadsPoolsAndShowsPane() throws Exception {
        TestActivePoolsController apc = (TestActivePoolsController) getField(controller, "activePoolsController");
        AnchorPane activePane = (AnchorPane) getField(controller, "active_pools_pane");

        activePane.setVisible(false);
        invokeNoArg("handleActivePoolButton");

        assertTrue(activePane.isVisible(), "active_pools_pane should be visible after pressing active pools button");
        assertTrue(apc.loadAndDisplayCalled, "ActivePoolsController.loadAndDisplayActivePools should be called");
    }

    @Test
    void testDelegatedNewPoolHandlers_callUnderlyingController() throws Exception {
        TestNewPoolController npc = (TestNewPoolController) getField(controller, "newPoolController");

        invokeNoArg("handleAddParticipant");
        invokeNoArg("handleCreatePool");
        invokeNoArg("handleBackButton");

        assertTrue(npc.addParticipantCalled, "NewPoolController.handleAddParticipant should be delegated");
        assertTrue(npc.createPoolCalled, "NewPoolController.handleCreatePool should be delegated");
        assertTrue(npc.backCalled, "NewPoolController.handleBackButton should be delegated");
    }

    @Test
    void testDelegatedActivePoolsAndInfoBackHandlers() throws Exception {
        TestActivePoolsController apc = (TestActivePoolsController) getField(controller, "activePoolsController");
        TestAppInfoController aic = (TestAppInfoController) getField(controller, "appInfoController");

        invokeNoArg("handleActivePoolsBackButton");
        invokeNoArg("handleAppInfoBackButton");

        assertTrue(apc.backCalled, "ActivePoolsController.handleBackButton should be delegated");
        assertTrue(aic.backCalled, "AppInfoController.handleBackButton should be delegated");
    }

    @Test
    void testShowPoolDetails_setsPoolAndShowsDetailsPane() throws Exception {
        TestPoolDetailsController pdc = (TestPoolDetailsController) getField(controller, "poolDetailsController");
        AnchorPane detailsPane = (AnchorPane) getField(controller, "pool_details_pane");

        Pool p = new Pool();
        p.setId("p1");
        p.setName("Test Pool");

        detailsPane.setVisible(false);
        invokeOneArg("showPoolDetails", Pool.class, p);

        assertTrue(detailsPane.isVisible(), "pool_details_pane should be visible after showing pool details");
        assertSame(p, pdc.lastSetPool, "PoolDetailsController.setCurrentPool should be called with the chosen pool");
    }

    // Reflection helper to read private field
    private Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    // ----- Test doubles -----
    public static class TestNewPoolController extends NewPoolController {
        boolean cleanFormCalled = false;
        boolean addParticipantCalled = false;
        boolean createPoolCalled = false;
        boolean backCalled = false;

        @Override
        public void cleanForm() {
            // Mark called but do not invoke super.cleanForm() because the
            // NewPoolController's UI fields are not initialized in this unit test.
            cleanFormCalled = true;
        }

        @Override
        public void handleAddParticipant() {
            addParticipantCalled = true;
        }

        @Override
        public void handleCreatePool() {
            createPoolCalled = true;
        }

        @Override
        public void handleBackButton() {
            backCalled = true;
        }
    }

    public static class TestActivePoolsController extends ActivePoolsController {
        boolean loadAndDisplayCalled = false;
        boolean backCalled = false;

        @Override
        public void loadAndDisplayActivePools() {
            loadAndDisplayCalled = true;
            // do not call super to avoid IO/file interactions during unit test
        }

        @Override
        public void handleBackButton() {
            backCalled = true;
        }
    }

    public static class TestAppInfoController extends AppInfoController {
        boolean backCalled = false;

        @Override
        public void handleBackButton() {
            backCalled = true;
        }
    }

    public static class TestPoolDetailsController extends PoolDetailsController {
        Pool lastSetPool = null;

        @Override
        public void setCurrentPool(Pool pool) {
            lastSetPool = pool;
        }

        @Override
        public void handleBackButton() {
            // noop
        }
    }

    @Test
    public void testSwitchToActivePoolsFromDetails_callsActiveLoadAndShowsPane() throws Exception {
        // Use the controller instance prepared in start(); create a fresh AppController for this unit-style test
        AppController controller = new AppController();

        AnchorPane main = new AnchorPane();
        AnchorPane newPool = new AnchorPane();
        AnchorPane activePools = new AnchorPane();
        AnchorPane appInfo = new AnchorPane();
        AnchorPane poolDetails = new AnchorPane();

        setField(controller, "main_screen", main);
        setField(controller, "new_pool_pane", newPool);
        setField(controller, "active_pools_pane", activePools);
        setField(controller, "app_info_pane", appInfo);
        setField(controller, "pool_details_pane", poolDetails);

        AtomicBoolean loadCalled = new AtomicBoolean(false);
        ActivePoolsController testActive = new ActivePoolsController() {
            @Override
            public void loadAndDisplayActivePools() {
                loadCalled.set(true);
            }
        };
        setField(controller, "activePoolsController", testActive);

        Method m = AppController.class.getDeclaredMethod("switchToActivePoolsFromDetails");
        m.setAccessible(true);
        m.invoke(controller);

        assertTrue(activePools.isVisible(), "Active pools pane should be visible after switching from details");
        assertTrue(loadCalled.get(), "ActivePoolsController.loadAndDisplayActivePools should have been called");
    }

    @Test
    public void testHandlePoolDetailsBackButton_delegatesToPoolDetailsController() throws Exception {
        AppController controller = new AppController();

        AnchorPane dummy = new AnchorPane();
        setField(controller, "main_screen", dummy);
        setField(controller, "new_pool_pane", dummy);
        setField(controller, "active_pools_pane", dummy);
        setField(controller, "app_info_pane", dummy);
        setField(controller, "pool_details_pane", dummy);

        AtomicBoolean backCalled = new AtomicBoolean(false);
        PoolDetailsController testDetails = new PoolDetailsController() {
            @Override
            public void handleBackButton() {
                backCalled.set(true);
            }
        };
        setField(controller, "poolDetailsController", testDetails);

        Method m = AppController.class.getDeclaredMethod("handlePoolDetailsBackButton");
        m.setAccessible(true);
        m.invoke(controller);

        assertTrue(backCalled.get(), "PoolDetailsController.handleBackButton should have been delegated to and called");
    }
}
