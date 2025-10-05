/**
 * AI: Claude Sonnet 3.5 used for test generation.
 * Quality control: Code reviewed and tests verified to pass.
 */

package ui;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import core.Expense;
import core.Pool;
import core.User;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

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
    controller.initialize(
      container,
      () -> navigatedBack = true,
      pool -> { /* no-op for tests */ }
    );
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

  @Test
  void emptyListShowsMessage() throws Exception {
    display(List.of());

    assertEquals(1, container.getChildren().size(), "one empty-state node expected");
    Node node = container.getChildren().get(0);
    boolean hasMsg = node.lookupAll(".label").stream()
      .map(n -> ((Label) n).getText())
      .anyMatch(t -> t.contains("No active pools"));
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

    boolean hasName = card.lookupAll(".label").stream()
      .map(n -> ((Label) n).getText())
      .anyMatch(t -> t.contains("Trip"));
    assertTrue(hasName, "card should show pool name");

    boolean hasAlice = card.lookupAll(".label").stream()
      .map(n -> ((Label) n).getText())
      .anyMatch(t -> t.contains("Alice"));
    assertTrue(hasAlice, "card should list Alice");

    boolean hasSummary = card.lookupAll(".label").stream()
      .map(n -> ((Label) n).getText())
      .anyMatch(t -> t.contains("Expenses: 1 items") && t.contains("42.00"));
    assertTrue(hasSummary, "card should show expenses summary");
  }

  @Test
  void backButtonCallsCallback() throws Exception {
    runOnFxThread(() -> controller.handleBackButton());
    assertTrue(navigatedBack, "onNavigateToMain should be invoked");
  }
}
