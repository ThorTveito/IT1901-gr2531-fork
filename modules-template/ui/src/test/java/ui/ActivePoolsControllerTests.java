/**
 * AI: Claude Sonnet 3.5 used for test generation.
 * Quality control: Code reviewed and tests verified to pass.
 */

package ui;

import static org.junit.jupiter.api.Assertions.*;

import core.Expense;
import core.Pool;
import core.User;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ActivePoolsControllerTests {

  private ActivePoolsController controller;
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
    controller = new ActivePoolsController();
    container = new VBox();
    navigatedBack = false;
    controller.initialize(container, () -> navigatedBack = true, pool -> { assertNotNull(pool); });
  }

  private void runOnFxThread(Runnable r) throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    Platform.runLater(() -> { try { r.run(); } finally { latch.countDown(); } });
    if (!latch.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("FX action timeout");
  }

  private void display(List<Pool> pools) throws Exception {
    Method m = ActivePoolsController.class.getDeclaredMethod("displayPools", List.class);
    m.setAccessible(true);
    runOnFxThread(() -> {
      try { m.invoke(controller, pools); }
      catch (Exception e) { throw new RuntimeException(e); }
    });
  }

  private static List<Label> allLabels(Node node) {
    List<Label> acc = new ArrayList<>();
    collect(node, acc);
    return acc;
  }

  private static void collect(Node n, List<Label> acc) {
    if (n instanceof Label l) {
      acc.add(l);
    }
    if (n instanceof Parent p) {
      for (Node c : p.getChildrenUnmodifiable()) collect(c, acc);
    }
  }

  @Test
  void emptyListShowsMessage() throws Exception {
    display(List.of());

    assertEquals(1, container.getChildren().size(), "one empty-state node expected");
    Node node = container.getChildren().get(0);
    boolean hasMsg = allLabels(node).stream().map(Label::getText).anyMatch(t -> t.contains("No active pools"));
    assertTrue(hasMsg, "should show 'No active pools' message");
  }

  @Test
  void rendersSinglePoolCard() throws Exception {
    User alice = new User(UUID.randomUUID().toString(), "Alice");
    Pool pool = new Pool(UUID.randomUUID().toString(), "Trip", List.of(alice));
    pool.addExpense(new Expense(UUID.randomUUID().toString(), "Lunch", 42.0, alice, List.of(alice)));

    display(List.of(pool));

    assertEquals(1, container.getChildren().size(), "one card");
    Node card = container.getChildren().get(0);

    List<String> texts = allLabels(card).stream().map(Label::getText).toList();

    assertTrue(texts.stream().anyMatch(t -> t.contains("Trip")), "card should show pool name");
    assertTrue(texts.stream().anyMatch(t -> t.contains("Alice")), "card should list Alice");
    // Be robust to locale for decimals, only assert expenses count and presence of total section
    assertTrue(texts.stream().anyMatch(t -> t.contains("Expenses: 1 items")), "should show 'Expenses: 1 items'");
    assertTrue(texts.stream().anyMatch(t -> t.contains("Total: $")), "should show total amount section");
  }

  @Test
  void backButtonCallsCallback() throws Exception {
    runOnFxThread(() -> controller.handleBackButton());
    assertTrue(navigatedBack, "onNavigateToMain should be invoked");
  }

  @Test
  public void testCreatePoolCard_clickTriggersOnPoolSelected() throws Exception {
    // create card via reflection and simulate click
    Pool p = new Pool("id", "TestPool", java.util.List.of());

    java.lang.reflect.Method m = ActivePoolsController.class.getDeclaredMethod("createPoolCard", Pool.class);
    m.setAccessible(true);
    VBox card = (VBox) m.invoke(controller, p);

    AtomicBoolean clicked = new AtomicBoolean(false);
    // re-initialize to inject onPoolSelected consumer
    controller.initialize(container, () -> {}, pool -> { clicked.set(true); assertNotNull(pool); });

    // simulate click
    MouseEvent me = new MouseEvent(
            MouseEvent.MOUSE_CLICKED,
            0, 0, 0, 0,
            MouseButton.PRIMARY, 1,
            true, true, true, true,
            true, true, true, true,
            true, true, null);
    card.getOnMouseClicked().handle(me);

    assertTrue(clicked.get(), "Clicking the card should invoke onPoolSelected consumer");
  }

  @Test
  public void createCard_and_hover_handlers_do_not_throw() throws Exception {
    Pool p = new Pool("p1", "Pool 1", Collections.singletonList(new User("u1", "Alice")));

    Method m = controller.getClass().getDeclaredMethod("createPoolCard", core.Pool.class);
    m.setAccessible(true);
    VBox card = (VBox) m.invoke(controller, p);
    assertNotNull(card, "createPoolCard should return a VBox card");

    // Simulate mouse entered
    var onEnter = card.getOnMouseEntered();
    assertNotNull(onEnter, "mouse entered handler exists");
    MouseEvent enterEvent = new MouseEvent(MouseEvent.MOUSE_ENTERED, 0,0,0,0, null, 0,
        false,false,false,false,false,false,false,false,false,false, null);
    onEnter.handle(enterEvent);

    // Simulate mouse exited
    var onExit = card.getOnMouseExited();
    assertNotNull(onExit, "mouse exited handler exists");
    MouseEvent exitEvent = new MouseEvent(MouseEvent.MOUSE_EXITED, 0,0,0,0, null, 0,
        false,false,false,false,false,false,false,false,false,false, null);
    onExit.handle(exitEvent);

    // Simulate click: should invoke the onMouseClicked handler (no-op in this test)
    var onClick = card.getOnMouseClicked();
    assertNotNull(onClick, "mouse clicked handler exists");
    MouseEvent clickEvent = new MouseEvent(MouseEvent.MOUSE_CLICKED, 0,0,0,0, null, 1,
        false,false,false,false,false,false,false,false,false,false, null);
    onClick.handle(clickEvent);
  }
}
