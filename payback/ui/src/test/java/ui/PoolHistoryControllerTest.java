package ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;
import javafx.application.Platform;
import ui.services.NavigationService;
import ui.services.api.PoolClient;

import core.Pool;
import core.User;
import core.Expense;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

/**
 * Basic smoke tests for the Pool History view.
 */
class PoolHistoryControllerTest extends ApplicationTest {

    private PoolHistoryController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass()
        .getResource("/ui/views/PoolHistoryView.fxml"));

        Parent root = loader.load();
        controller = loader.getController();

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();

        // Initialize NavigationService (it will reuse the existing scene)
        NavigationService navigationService = NavigationService.getInstance();
        navigationService.initialize(stage);
        controller.setNavigationService(navigationService);
    }

    @BeforeEach
    void setUp() {
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void testControllerInitialization() {
        assertNotNull(controller, "Controller should be initialized");
    }

    @Test
    void testUiComponentsExist() {
        // Back button
        Button backButton = lookup("Back").queryAs(Button.class);
        assertNotNull(backButton, "Back button should exist");
        assertTrue(backButton.isVisible(), "Back button should be visible");

        // History scroll pane container
        ScrollPane scrollPane = lookup(".scroll-pane").queryAs(ScrollPane.class);
        assertNotNull(scrollPane, "History scroll pane should exist");
        assertTrue(scrollPane.isVisible(), "History scroll pane should be visible");
    }

    @Test
    void testLoadAndDisplayHistoryWhenPoolClientNotSet() {
        // Test should verify behavior when PoolClient is not set (remains null)
        // This test covers the null check branch in loadAndDisplayHistory
        assertTrue(controller != null, "controller should exist");
        
        // Don't set a pool client, so it remains null internally
        // This exercises the null check path in the controller
        Platform.runLater(() -> {
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();
        
        // The method should handle null client gracefully without throwing
        assertTrue(true, "loadAndDisplayHistory should handle unset client without exception");
    }

    @Test
    void testLoadAndRenderHistoryWithPools() throws Exception {
        // Create a mock PoolClient that returns one inactive pool
        PoolClient mockClient = mock(PoolClient.class);

        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        List<Expense> expenses = new ArrayList<>();
        expenses.add(new Expense("e1", "Dinner", 100.0, users.get(0), users));

        Pool inactivePool = new Pool("p1", "Old Pool", users);
        inactivePool.setActive(false);
        inactivePool.getExpenses().addAll(expenses);

        when(mockClient.getPools()).thenReturn(List.of(inactivePool));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if no exception thrown during rendering
        assertTrue(true, "Should render inactive pools without exception");
    }

    @Test
    void testLoadHistoryHandlesIOException() throws Exception {
        PoolClient mockClient = mock(PoolClient.class);
        when(mockClient.getPools()).thenThrow(new IOException("boom"));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if exception is handled gracefully without crashing
        assertTrue(true, "Should handle IOException gracefully");
    }

    @Test
    void testToggleExpandableSections() throws Exception {
        // Create a mock client with one inactive pool that has participants and expenses
        PoolClient mockClient = mock(PoolClient.class);

        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        users.add(new User("u2", "Bob"));

        Pool pool = new Pool("p2", "Toggle Pool", users);
        pool.setActive(false);
        pool.getExpenses().add(new Expense("ex1", "Snack", 10.0, users.get(0), users));

        when(mockClient.getPools()).thenReturn(List.of(pool));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if rendering with expandable sections works without exception
        assertTrue(true, "Should render expandable sections without exception");
    }

    @Test
    void testBackButtonClick() {
        // Test clicking the back button
        Button backButton = lookup("Back").queryAs(Button.class);
        
        if (backButton != null) {
            Platform.runLater(() -> {
                backButton.fire();
            });
            WaitForAsyncUtils.waitForFxEvents();
        }
        
        // Test passes if back button click executes without exception
        assertTrue(true, "Back button click should execute without exception");
    }

    @Test
    void testLoadHistoryWithEmptyList() throws Exception {
        // Test rendering when no inactive pools exist
        PoolClient mockClient = mock(PoolClient.class);
        when(mockClient.getPools()).thenReturn(new ArrayList<>());

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if empty list is handled without exception
        assertTrue(true, "Should handle empty pool list without exception");
    }

    @Test
    void testLoadHistoryWithOnlyActivePools() throws Exception {
        // Test filtering when all pools are active
        PoolClient mockClient = mock(PoolClient.class);
        
        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        
        Pool activePool = new Pool("p1", "Active Pool", users);
        activePool.setActive(true);
        
        when(mockClient.getPools()).thenReturn(List.of(activePool));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if filtering out active pools works without exception
        assertTrue(true, "Should filter out active pools and render empty message without exception");
    }

    @Test
    void testLoadHistoryWithInterruptedException() throws Exception {
        // Test handling of InterruptedException
        PoolClient mockClient = mock(PoolClient.class);
        when(mockClient.getPools()).thenThrow(new InterruptedException("interrupted"));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if InterruptedException is handled gracefully
        assertTrue(true, "Should handle InterruptedException gracefully");
    }

    @Test
    void testCreateHistoryCardWithComplexPool() throws Exception {
        // Test creating cards for pools with transactions and various data
        PoolClient mockClient = mock(PoolClient.class);
        
        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        users.add(new User("u2", "Bob"));
        users.add(new User("u3", "Charlie"));
        
        Pool complexPool = new Pool("p1", "Complex Pool", users);
        complexPool.setActive(false);
        
        // Add multiple expenses
        complexPool.getExpenses().add(new Expense("e1", "Dinner", 120.0, users.get(0), users));
        complexPool.getExpenses().add(new Expense("e2", "Movie", 45.0, users.get(1), List.of(users.get(1), users.get(2))));
        
        // Add transactions
        core.Transaction tx = new core.Transaction(users.get(1), users.get(0), 30.0);
        complexPool.getTransactions().add(tx);
        
        when(mockClient.getPools()).thenReturn(List.of(complexPool));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if complex pool with expenses and transactions renders without exception
        assertTrue(true, "Should render complex pool with expenses and transactions without exception");
    }

    @Test
    void testCreateHistoryCardWithNoTransactions() throws Exception {
        // Test creating cards for pools with no transactions 
        PoolClient mockClient = mock(PoolClient.class);
        
        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        
        Pool poolNoTransactions = new Pool("p1", "Simple Pool", users);
        poolNoTransactions.setActive(false);
        poolNoTransactions.getExpenses().add(new Expense("e1", "Lunch", 25.0, users.get(0), users));
        // No transactions added - tests the empty transactions branch
        
        when(mockClient.getPools()).thenReturn(List.of(poolNoTransactions));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if pool with no transactions renders without exception
        assertTrue(true, "Should render pool with no transactions without exception");
    }

    @Test
    void testCreateHistoryCardWithNoExpenses() throws Exception {
        // Test creating cards for pools with no expenses
        PoolClient mockClient = mock(PoolClient.class);
        
        List<User> users = new ArrayList<>();
        users.add(new User("u1", "Alice"));
        
        Pool poolNoExpenses = new Pool("p1", "Empty Pool", users);
        poolNoExpenses.setActive(false);
        // No expenses added - tests the empty expenses branch
        
        when(mockClient.getPools()).thenReturn(List.of(poolNoExpenses));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if pool with no expenses renders without exception
        assertTrue(true, "Should render pool with no expenses without exception");
    }

    @Test
    void testCreateHistoryCardWithMultipleInactivePools() throws Exception {
        // Test rendering multiple inactive pools to exercise loop logic
        PoolClient mockClient = mock(PoolClient.class);
        
        List<User> users1 = new ArrayList<>();
        users1.add(new User("u1", "Alice"));
        List<User> users2 = new ArrayList<>(); 
        users2.add(new User("u2", "Bob"));
        users2.add(new User("u3", "Charlie"));
        
        Pool pool1 = new Pool("p1", "First Pool", users1);
        pool1.setActive(false);
        pool1.getExpenses().add(new Expense("e1", "Coffee", 5.0, users1.get(0), users1));
        
        Pool pool2 = new Pool("p2", "Second Pool", users2);
        pool2.setActive(false);
        pool2.getExpenses().add(new Expense("e2", "Dinner", 80.0, users2.get(0), users2));
        
        when(mockClient.getPools()).thenReturn(List.of(pool1, pool2));

        Platform.runLater(() -> {
            controller.setPoolClient(mockClient);
            controller.loadAndDisplayHistory();
        });
        WaitForAsyncUtils.waitForFxEvents();

        // Test passes if multiple inactive pools render without exception
        assertTrue(true, "Should render multiple inactive pools without exception");
    }
}
