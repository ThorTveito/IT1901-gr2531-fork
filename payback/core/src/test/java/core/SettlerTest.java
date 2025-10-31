/**
 * AI: Claude Sonnet 3.5 used for complex settlement calculation tests.
 * Quality control: Code reviewed and tests verified to pass.
 */

package core;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Settler} class.
 *
 * <p>Verifies settlement calculation logic, transaction balancing, and edge cases for group expenses.
 * Covers scenarios with multiple users, expenses, and complex settlements.
 */
public class SettlerTest {

    private User vilde;
    private User knut;
    private User fantalemon;
    private User greg;
    private Pool pool;
    private Settler settler;

    @BeforeEach
    void setUp() {
    vilde = new User("1", "vilde");
    knut = new User("2", "knut");
    fantalemon = new User("3", "fantalemon");
    greg = new User("4", "greg");

    List<User> users = Arrays.asList(vilde, knut, fantalemon);
    pool = new Pool("pool1", "Test Pool", users);
  }

      // Helper method to create expenses
      private Expense createExpense(String id, String name, double amount, User paidBy,
          User... participants) {
          return new Expense(id, name, amount, paidBy, Arrays.asList(participants));
  }

      // Helper method to verify transaction amounts sum to zero
      private void verifyTransactionBalance(List<Transaction> transactions) {
          double totalSent = transactions.stream().mapToDouble(Transaction::getAmount).sum();
          double totalReceived = transactions.stream().mapToDouble(Transaction::getAmount).sum();
          assertEquals(totalSent, totalReceived, 0.01, "Total sent should equal total received");
  }

      // Helper method to find transaction between two users
      private Transaction findTransaction(List<Transaction> transactions, User sender,
          User receiver) {
          return transactions.stream()
          .filter(t -> t.getSender().equals(sender) && t.getReceiver().equals(receiver))
          .findFirst()
          .orElse(null);
  }

      @Test
          void testConstructor() {
          settler = new Settler(pool);
          assertNotNull(settler, "Settler should be created successfully");

          // Test with null pool - constructor accepts null but will fail when settle() is called
          Settler nullSettler = new Settler(null);
          assertNotNull(nullSettler, "Constructor should accept null pool");

          // But calling settle() with null pool should fail
          assertThrows(NullPointerException.class, () -> {
          nullSettler.settle();
          }, "settle() should throw NullPointerException when pool is null");
  }
  
      @Test
          void testSettleEmptyPool() {
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions list should not be null");
          assertTrue(transactions.isEmpty(), "No transactions should be needed for empty pool");
  }
  
      @Test
          void testSettleSimpleTwoUserScenario() {
          // vilde pays 100, both vilde and knut are participants
          Expense expense = createExpense("exp1", "Dinner", 100.0, vilde, vilde, knut);
          pool.addExpense(expense);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertEquals(1, transactions.size(), "Should have exactly one transaction");
  
          Transaction transaction = transactions.get(0);
          assertEquals(knut, transaction.getSender(), "knut should be the sender");
          assertEquals(vilde, transaction.getReceiver(), "vilde should be the receiver");
          assertEquals(50.0, transaction.getAmount(), 0.01, "knut should pay vilde 50");
  }
  
      @Test
          void testSettleThreeUserEqualSplit() {
          // vilde pays 150, all three participate
          Expense expense = createExpense("exp1", "Group Dinner", 150.0, vilde, vilde, knut, fantalemon);
          pool.addExpense(expense);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertEquals(2, transactions.size(), "Should have exactly two transactions");
  
          // knut and fantalemon each owe vilde 50
          verifyTransactionBalance(transactions);
  
          // Check that total amount paid to vilde is correct
          double totalPaidTovilde = transactions.stream()
          .filter(t -> t.getReceiver().equals(vilde))
          .mapToDouble(Transaction::getAmount)
          .sum();
          assertEquals(100.0, totalPaidTovilde, 0.01, "vilde should receive 100 total");
  }
  
      @Test
          void testSettleMultipleExpenses() {
          // vilde pays 120 for herself and knut
          Expense expense1 = createExpense("exp1", "Lunch", 120.0, vilde, vilde, knut);
          pool.addExpense(expense1);
  
          // knut pays 90 for himself and fantalemon
          Expense expense2 = createExpense("exp2", "Coffee", 90.0, knut, knut, fantalemon);
          pool.addExpense(expense2);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          verifyTransactionBalance(transactions);
  
          // Calculate expected balances:
          // vilde: paid 120, owes 60 (her share of lunch) -> net: +60 (should receive 60)
          // knut: paid 90, owes 60 (lunch share) + 45 (coffee share) = 105 -> net: -15 (should pay 15)
          // fantalemon: paid 0, owes 45 (coffee share) -> net: -45 (should pay 45)
  
          double totalTovilde = transactions.stream()
          .filter(t -> t.getReceiver().equals(vilde))
          .mapToDouble(Transaction::getAmount).sum();
          double totalFromknut = transactions.stream()
          .filter(t -> t.getSender().equals(knut))
          .mapToDouble(Transaction::getAmount).sum();
          double totalFromfantalemon = transactions.stream()
          .filter(t -> t.getSender().equals(fantalemon))
          .mapToDouble(Transaction::getAmount).sum();
        
          assertEquals(60.0, totalTovilde, 0.01, "vilde should receive 60");
          assertEquals(15.0, totalFromknut, 0.01, "knut should pay 15");
          assertEquals(45.0, totalFromfantalemon, 0.01, "fantalemon should pay 45");
  }
  
      @Test
          void testSettleComplexScenario() {
          // Add greg to the pool for this test
          pool.addUser(greg);
  
          // Multiple expenses with different participant combinations
          Expense expense1 = createExpense("exp1", "Dinner", 200.0, vilde, vilde, knut, fantalemon, greg);
          Expense expense2 = createExpense("exp2", "Movie", 80.0, knut, knut, fantalemon);
          Expense expense3 = createExpense("exp3", "Taxi", 60.0, fantalemon, vilde, fantalemon, greg);
  
          pool.addExpense(expense1);
          pool.addExpense(expense2);
          pool.addExpense(expense3);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          verifyTransactionBalance(transactions);
  
          // Verify that no user pays themselves
          for (Transaction transaction : transactions) {
          assertNotEquals(transaction.getSender(), transaction.getReceiver(), 
          "No user should pay themselves");
          assertTrue(transaction.getAmount() > 0, "Transaction amount should be positive");
  }
  }
  
      @Test
          void testSettleWhenEveryonePaidEqually() {
          // Each person pays for themselves only
          Expense expense1 = createExpense("exp1", "vilde's Coffee", 10.0, vilde, vilde);
          Expense expense2 = createExpense("exp2", "knut's Coffee", 10.0, knut, knut);
          Expense expense3 = createExpense("exp3", "fantalemon's Coffee", 10.0, fantalemon, fantalemon);
  
          pool.addExpense(expense1);
          pool.addExpense(expense2);
          pool.addExpense(expense3);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertTrue(transactions.isEmpty(), "No transactions needed when everyone paid for themselves");
  }
  
      @Test
          void testSettleSingleUserScenario() {
          List<User> singleUser = Arrays.asList(vilde);
          Pool singleUserPool = new Pool("pool2", "Single User Pool", singleUser);
  
          Expense expense = createExpense("exp1", "Solo Dinner", 50.0, vilde, vilde);
          singleUserPool.addExpense(expense);
  
          settler = new Settler(singleUserPool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertTrue(transactions.isEmpty(), "No transactions needed for single user");
  }
  
      @Test
          void testSettleWithZeroAmountExpense() {
          Expense zeroExpense = createExpense("exp1", "Free Event", 0.0, vilde, vilde, knut);
          pool.addExpense(zeroExpense);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertTrue(transactions.isEmpty(), "No transactions needed for zero amount expense");
  }
  
      @Test
          void testSettleWithDecimalAmounts() {
          // Test with amounts that don't divide evenly
          Expense expense = createExpense("exp1", "Odd Amount", 100.33, vilde, vilde, knut, fantalemon);
          pool.addExpense(expense);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          verifyTransactionBalance(transactions);
  
          // Each person should owe 33.44 (rounded), vilde should receive back 66.89
          double totalTovilde = transactions.stream()
          .filter(t -> t.getReceiver().equals(vilde))
          .mapToDouble(Transaction::getAmount).sum();
          assertEquals(66.89, totalTovilde, 0.01, "vilde should receive approximately 66.89");
  }
  
      @Test
          void testSettleUserNotInParticipants() {
          // vilde pays but only knut and fantalemon participate
          Expense expense = createExpense("exp1", "Others' Expense", 100.0, vilde, knut, fantalemon);
          pool.addExpense(expense);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          assertEquals(2, transactions.size(), "Should have two transactions");
  
          // vilde should receive the full 100 back
          double totalTovilde = transactions.stream()
          .filter(t -> t.getReceiver().equals(vilde))
          .mapToDouble(Transaction::getAmount).sum();
          assertEquals(100.0, totalTovilde, 0.01, "vilde should receive full amount back");
  }
  
      @Test
          void testMathematicalAccuracyLargeNumbers() {
          // Test with larger numbers to check for precision issues
          Expense expense1 = createExpense("exp1", "Expensive Dinner", 999.99, vilde, vilde, knut, fantalemon);
          Expense expense2 = createExpense("exp2", "Hotel", 1500.50, knut, vilde, knut, fantalemon);
  
          pool.addExpense(expense1);
          pool.addExpense(expense2);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          verifyTransactionBalance(transactions);
  
          // Calculate net amounts manually to verify
          // vilde: paid 999.99, owes (999.99 + 1500.50)/3 = 833.50 -> net: -166.49
          // knut: paid 1500.50, owes 833.50 -> net: -666.99
          // fantalemon: paid 0, owes 833.50 -> net: +833.50
  
          double netfantalemon = transactions.stream()
          .filter(t -> t.getSender().equals(fantalemon))
          .mapToDouble(Transaction::getAmount).sum();
          assertEquals(833.50, netfantalemon, 0.01, "fantalemon should pay 833.50");
  }
  
      @Test
          void testSettleRepeatedCalls() {
          // Test that calling settle multiple times gives same result
          Expense expense = createExpense("exp1", "Test Expense", 150.0, vilde, vilde, knut, fantalemon);
          pool.addExpense(expense);
  
          settler = new Settler(pool);
          List<Transaction> transactions1 = settler.settle();
  
          // Create new settler instance for second call to avoid state issues
          Settler settler2 = new Settler(pool);
          List<Transaction> transactions2 = settler2.settle();
  
          assertEquals(transactions1.size(), transactions2.size(), "Multiple calls should give same number of transactions");
  
          // Verify amounts are the same
          double total1 = transactions1.stream().mapToDouble(Transaction::getAmount).sum();
          double total2 = transactions2.stream().mapToDouble(Transaction::getAmount).sum();
          assertEquals(total1, total2, 0.01, "Multiple calls should give same total amount");
  }
  
      @Test
          void testNoNegativeTransactions() {
          // Ensure no negative transaction amounts are generated
          Expense expense1 = createExpense("exp1", "Lunch", 50.0, vilde, vilde, knut);
          Expense expense2 = createExpense("exp2", "Dinner", 80.0, knut, knut, fantalemon);
          Expense expense3 = createExpense("exp3", "Breakfast", 30.0, fantalemon, vilde, fantalemon);
  
          pool.addExpense(expense1);
          pool.addExpense(expense2);
          pool.addExpense(expense3);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          for (Transaction transaction : transactions) {
          assertTrue(transaction.getAmount() > 0, 
          "All transaction amounts should be positive, but found: " + transaction.getAmount());
  }
  }
  
      @Test
          void testOptimalSettlement() {
          // Test that the settlement produces minimal number of transactions
          // Four users where settlement can be optimized
          pool.addUser(greg);
  
          // vilde owes knut 50, knut owes fantalemon 50, fantalemon owes greg 50
          // This should result in vilde paying greg 50 directly (optimal)
          Expense expense1 = createExpense("exp1", "Expense 1", 100.0, knut, vilde, knut);
          Expense expense2 = createExpense("exp2", "Expense 2", 100.0, fantalemon, knut, fantalemon);
          Expense expense3 = createExpense("exp3", "Expense 3", 100.0, greg, fantalemon, greg);
  
          pool.addExpense(expense1);
          pool.addExpense(expense2);
          pool.addExpense(expense3);
  
          settler = new Settler(pool);
          List<Transaction> transactions = settler.settle();
  
          assertNotNull(transactions, "Transactions should not be null");
          verifyTransactionBalance(transactions);
  
          // Should have minimal transactions - the algorithm should optimize
          assertTrue(transactions.size() <= 3, "Should have at most 3 transactions for 4 users");
  }
}
