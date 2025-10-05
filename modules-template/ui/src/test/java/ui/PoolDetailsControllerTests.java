package ui;

import static org.junit.jupiter.api.Assertions.*;

import core.Expense;
import core.Pool;
import core.User;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class PoolDetailsControllerTests {

    private PoolDetailsController controller;
    private Label titleLabel;
    private VBox container;
    private boolean navigatedBack;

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

    @BeforeEach
    void setup() {
        controller = new PoolDetailsController();
        titleLabel = new Label();
        container = new VBox();
        navigatedBack = false;
        controller.initialize(titleLabel, container, () -> navigatedBack = true);
    }

    @Test
    void setCurrentPoolRendersDetails() throws Exception {
        User alice = new User(UUID.randomUUID().toString(), "Alice");
        User bob = new User(UUID.randomUUID().toString(), "Bob");
        Pool pool = new Pool(UUID.randomUUID().toString(), "Trip", List.of(alice, bob));
        pool.addExpense(new Expense(UUID.randomUUID().toString(), "Lunch", 20.0, alice, List.of(alice, bob)));

        runOnFxThread(() -> controller.setCurrentPool(pool));

        assertEquals("Trip", titleLabel.getText(), "title should match pool name");
        assertFalse(container.getChildren().isEmpty(), "details should be rendered");
    }

    @Test
    void addParticipantFlowAddsAndPersistsInUi() throws Exception {
        // Start with one user
        User alice = new User(UUID.randomUUID().toString(), "Alice");
        Pool pool = new Pool(UUID.randomUUID().toString(), "Trip", List.of(alice));

        runOnFxThread(() -> controller.setCurrentPool(pool));

        TextField participantNameField = getPrivateField(controller, "participantNameField");
        Button addParticipantButton = getPrivateField(controller, "addParticipantButton");

        runOnFxThread(() -> participantNameField.setText("Bob"));
        runOnFxThread(addParticipantButton::fire);

        // Re-rendered, UI container should not be empty
        assertFalse(container.getChildren().isEmpty(), "details should re-render after adding participant");
        assertTrue(titleLabel.getText().contains("Trip"));
    }

    @Test
    void addExpenseValidatesInputsAndAdds() throws Exception {
        User alice = new User(UUID.randomUUID().toString(), "Alice");
        User bob = new User(UUID.randomUUID().toString(), "Bob");
        Pool pool = new Pool(UUID.randomUUID().toString(), "Trip", List.of(alice, bob));

        runOnFxThread(() -> controller.setCurrentPool(pool));

        TextField expenseNameField = getPrivateField(controller, "expenseNameField");
        TextField expenseAmountField = getPrivateField(controller, "expenseAmountField");
        ComboBox<String> paidByComboBox = getPrivateField(controller, "paidByComboBox");
        Button addExpenseButton = getPrivateField(controller, "addExpenseButton");

        // Invalid: empty fields
        runOnFxThread(addExpenseButton::fire);

        // Valid
        runOnFxThread(() -> {
            expenseNameField.setText("Taxi");
            expenseAmountField.setText("15.5");
            paidByComboBox.setValue("Alice");
        });
        runOnFxThread(addExpenseButton::fire);

        // Expect UI to re-render after adding expense
        assertFalse(container.getChildren().isEmpty());
    }

    @Test
    void backButtonCallsCallback() throws Exception {
        runOnFxThread(controller::handleBackButton);
        assertTrue(navigatedBack, "should navigate back");
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    private void runOnFxThread(Runnable r) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> { try { r.run(); } finally { latch.countDown(); } });
        if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX action timeout");
    }

    // Helper to invoke a private no-arg method on the FX thread
    private void invokeNoArg(Object target, String methodName) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        runOnFxThread(() -> {
            try { m.invoke(target); } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    // Helper to read any private field (non-generic)
    private Object readField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    // ----- Tests merged from PoolDetailsControllerSuccessTest.java -----
    @Test
    public void testAddParticipant_successPath_updatesPoolAndDisplays() throws Exception {
        Pool pool = new Pool("pid","MyPool", List.of(new User("u1","Alice")));

        runOnFxThread(() -> controller.setCurrentPool(pool));

        javafx.scene.control.TextField participantNameField = getPrivateField(controller, "participantNameField");

        runOnFxThread(() -> participantNameField.setText("Bob"));
        // invoke handler
        invokeNoArg(controller, "handleAddParticipant");

        assertEquals(2, pool.getUsers().size());

        // cleanup possible created file
        Files.deleteIfExists(Path.of("data", "Active_pools.json"));
    }

    @Test
    public void testAddExpense_successPath_updatesPool() throws Exception {
        User alice = new User("u1","Alice");
        Pool pool = new Pool("pid","MyPool", List.of(alice));

        runOnFxThread(() -> controller.setCurrentPool(pool));

        javafx.scene.control.TextField en = getPrivateField(controller, "expenseNameField");
        javafx.scene.control.TextField ea = getPrivateField(controller, "expenseAmountField");
        javafx.scene.control.ComboBox<String> pb = getPrivateField(controller, "paidByComboBox");

        runOnFxThread(() -> {
            en.setText("Lunch");
            ea.setText("12.50");
            pb.getItems().add("Alice");
            pb.setValue("Alice");
        });

        // Check participant checkbox container and add a selected checkbox
        javafx.scene.layout.VBox pc = getPrivateField(controller, "participantCheckboxContainer");
        runOnFxThread(() -> {
            javafx.scene.control.CheckBox cb = new javafx.scene.control.CheckBox("Alice");
            cb.setSelected(true);
            pc.getChildren().add(cb);
        });

        invokeNoArg(controller, "handleAddExpense");

        assertEquals(1, pool.getExpenses().size());

        Files.deleteIfExists(Path.of("data", "Active_pools.json"));
    }

    // ----- Tests merged from PoolDetailsControllerValidationTest.java -----
    @Test
    void addParticipant_emptyName_showsValidation() throws Exception {
        Pool p = new Pool(UUID.randomUUID().toString(), "P", List.of(new User(UUID.randomUUID().toString(), "A")));
        runOnFxThread(() -> controller.setCurrentPool(p));

        invokeNoArg(controller, "handleAddParticipant");

        Label feedback = (Label) getPrivateField(controller, "feedbackLabel");
        assertEquals("Please enter a participant name.", feedback.getText());
    }

    @Test
    void addParticipant_duplicateName_showsValidation() throws Exception {
        User existing = new User(UUID.randomUUID().toString(), "Alice");
        Pool p = new Pool(UUID.randomUUID().toString(), "P2", List.of(existing));
        runOnFxThread(() -> controller.setCurrentPool(p));

        javafx.scene.control.TextField nameField = getPrivateField(controller, "participantNameField");
        runOnFxThread(() -> nameField.setText("Alice"));

        invokeNoArg(controller, "handleAddParticipant");

        Label feedback = (Label) getPrivateField(controller, "feedbackLabel");
        assertEquals("A participant with this name already exists.", feedback.getText());
    }

    @Test
    void addExpense_missingName_showsValidation() throws Exception {
        Pool p = new Pool(UUID.randomUUID().toString(), "P3", List.of(new User(UUID.randomUUID().toString(), "Bob")));
        runOnFxThread(() -> controller.setCurrentPool(p));

        invokeNoArg(controller, "handleAddExpense");

        Label fb = (Label) getPrivateField(controller, "expenseFeedbackLabel");
        assertEquals("Please enter an expense name.", fb.getText());
    }

    @Test
    void addExpense_missingAmount_showsValidation() throws Exception {
        Pool p = new Pool(UUID.randomUUID().toString(), "P4", List.of(new User(UUID.randomUUID().toString(), "Bob")));
        runOnFxThread(() -> controller.setCurrentPool(p));

        javafx.scene.control.TextField nameField = getPrivateField(controller, "expenseNameField");
        runOnFxThread(() -> nameField.setText("Lunch"));

        invokeNoArg(controller, "handleAddExpense");

        Label fb = (Label) getPrivateField(controller, "expenseFeedbackLabel");
        assertEquals("Please enter an amount.", fb.getText());
    }

    @Test
    void addExpense_missingPayer_showsValidation() throws Exception {
        Pool p = new Pool(UUID.randomUUID().toString(), "P5", List.of(new User(UUID.randomUUID().toString(), "Bob")));
        runOnFxThread(() -> controller.setCurrentPool(p));

        javafx.scene.control.TextField nameField = getPrivateField(controller, "expenseNameField");
        runOnFxThread(() -> nameField.setText("Taxi"));
        javafx.scene.control.TextField amountField = getPrivateField(controller, "expenseAmountField");
        runOnFxThread(() -> amountField.setText("20"));

        invokeNoArg(controller, "handleAddExpense");

        Label fb = (Label) getPrivateField(controller, "expenseFeedbackLabel");
        assertEquals("Please select who paid for this expense.", fb.getText());
    }

    @Test
    void addExpense_invalidAmount_showsValidation() throws Exception {
        User u = new User(UUID.randomUUID().toString(), "Carol");
        Pool p = new Pool(UUID.randomUUID().toString(), "P6", List.of(u));
        runOnFxThread(() -> controller.setCurrentPool(p));

        javafx.scene.control.TextField nameField = getPrivateField(controller, "expenseNameField");
        javafx.scene.control.TextField amountField = getPrivateField(controller, "expenseAmountField");
        runOnFxThread(() -> {
            nameField.setText("Coffee");
            amountField.setText("abc");
        });

        javafx.scene.control.ComboBox<String> paidBy = getPrivateField(controller, "paidByComboBox");
        runOnFxThread(() -> paidBy.setValue(u.getName()));

        invokeNoArg(controller, "handleAddExpense");

        Label fb = (Label) getPrivateField(controller, "expenseFeedbackLabel");
        assertEquals("Please enter a valid amount.", fb.getText());
    }

    @Test
    void addExpense_negativeAmount_showsValidation() throws Exception {
        User u = new User(UUID.randomUUID().toString(), "Dan");
        Pool p = new Pool(UUID.randomUUID().toString(), "P7", List.of(u));
        runOnFxThread(() -> controller.setCurrentPool(p));

        javafx.scene.control.TextField nameField = getPrivateField(controller, "expenseNameField");
        javafx.scene.control.TextField amountField = getPrivateField(controller, "expenseAmountField");
        runOnFxThread(() -> {
            nameField.setText("Dinner");
            amountField.setText("-5");
        });

        javafx.scene.control.ComboBox<String> paidBy = getPrivateField(controller, "paidByComboBox");
        runOnFxThread(() -> paidBy.setValue(u.getName()));

        invokeNoArg(controller, "handleAddExpense");

        Label fb = (Label) getPrivateField(controller, "expenseFeedbackLabel");
        assertEquals("Amount must be greater than 0.", fb.getText());
    }
}
