/**
 * AI: Claude Sonnet 3.5 used for test generation.
 * Quality control: Code reviewed and tests verified to pass.
 */

package core;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Pool} class.
 *
 * <p>Verifies correct construction, user/expense management, and pool state logic.
 * Covers edge cases for adding/removing users and expenses, and pool activation status.
 */
public class PoolTest {

  private Pool pool;
  private User user1;
  private User user2;
  private List<User> users;

  @BeforeEach
  void setUp() {
    user1 = new User("1", "Alice");
    user2 = new User("2", "Bob");
    users = new ArrayList<>();
    users.add(user1);
    users.add(user2);
    pool = new Pool("pool1", "Test Pool", users);
  }

  @Test
  void testPoolConstructor() {
    assertNotNull(pool, "Pool should not be null");
    assertEquals("pool1", pool.getId(), "Pool ID should be set correctly");
    assertEquals("Test Pool", pool.getName(), "Pool name should be set correctly");
    assertEquals(2, pool.getUsers().size(), "Pool should have 2 users");
    assertEquals(0, pool.getExpenses().size(), "Pool should start with no expenses");
    assertTrue(pool.isActive(), "New pool should be active");
  }

  @Test
  void testGetId() {
    assertEquals("pool1", pool.getId(), "getId should return correct ID");
  }

  @Test
  void testGetName() {
    assertEquals("Test Pool", pool.getName(), "getName should return correct name");
  }

  @Test
  void testGetUsers() {
    List<User> poolUsers = pool.getUsers();
    assertEquals(2, poolUsers.size(), "Should return correct number of users");
    assertTrue(poolUsers.contains(user1), "Should contain user1");
    assertTrue(poolUsers.contains(user2), "Should contain user2");

    // Test defensive copy
    assertNotSame(users, poolUsers, "Should return defensive copy, not original list");
  }

  @Test
  void testGetExpenses() {
    List<Expense> expenses = pool.getExpenses();
    assertEquals(0, expenses.size(), "Should start with no expenses");

    // Add expense and test
    User paidBy = user1;
    List<User> participants = List.of(user1, user2);
    Expense expense = new Expense("exp1", "Dinner", 100.0, paidBy, participants);
    pool.addExpense(expense);

    expenses = pool.getExpenses();
    assertEquals(1, expenses.size(), "Should have 1 expense after adding");
    assertEquals(expense, expenses.get(0), "Should contain the added expense");
  }

  @Test
  void testSetId() {
    pool.setId("newId");
    assertEquals("newId", pool.getId(), "ID should be updated");
  }

  @Test
  void testSetName() {
    pool.setName("New Pool Name");
    assertEquals("New Pool Name", pool.getName(), "Name should be updated");
  }

  @Test
  void testAddUser() {
    User user3 = new User("3", "Charlie");
    pool.addUser(user3);

    List<User> poolUsers = pool.getUsers();
    assertEquals(3, poolUsers.size(), "Pool should have 3 users after adding");
    assertTrue(poolUsers.contains(user3), "Pool should contain the new user");
  }

  @Test
  void testAddExpense() {
    User paidBy = user1;
    List<User> participants = List.of(user1, user2);
    Expense expense = new Expense("exp1", "Lunch", 50.0, paidBy, participants);

    pool.addExpense(expense);

    List<Expense> expenses = pool.getExpenses();
    assertEquals(1, expenses.size(), "Pool should have 1 expense after adding");
    assertEquals(expense, expenses.get(0), "Pool should contain the added expense");
  }

  @Test
  void testIsActive() {
    assertTrue(pool.isActive(), "New pool should be active by default");
  }

  @Test
  void testSetIsActive() {
    pool.setActive(false);
    assertFalse(pool.isActive(), "Pool should be inactive after setting to false");

    pool.setActive(true);
    assertTrue(pool.isActive(), "Pool should be active after setting to true");
  }

  @Test
  void testPoolWithEmptyUsersList() {
    List<User> emptyUsers = new ArrayList<>();
    Pool emptyPool = new Pool("empty", "Empty Pool", emptyUsers);

    assertEquals(0, emptyPool.getUsers().size(), "Pool with empty user list should have no users");
    assertTrue(emptyPool.isActive(), "Pool should still be active");
  }

  @Test
  void testPoolWithSingleUser() {
    List<User> singleUser = List.of(user1);
    Pool singleUserPool = new Pool("single", "Single User Pool", singleUser);

    assertEquals(1, singleUserPool.getUsers().size(), "Pool should have 1 user");
    assertEquals(user1, singleUserPool.getUsers().get(0), "Pool should contain the correct user");
  }

  @Test
  void testMultipleExpenses() {
    User paidBy1 = user1;
    User paidBy2 = user2;
    List<User> participants = List.of(user1, user2);

    Expense expense1 = new Expense("exp1", "Breakfast", 30.0, paidBy1, participants);
    Expense expense2 = new Expense("exp2", "Coffee", 10.0, paidBy2, participants);

    pool.addExpense(expense1);
    pool.addExpense(expense2);

    List<Expense> expenses = pool.getExpenses();
    assertEquals(2, expenses.size(), "Pool should have 2 expenses");
    assertTrue(expenses.contains(expense1), "Pool should contain expense1");
    assertTrue(expenses.contains(expense2), "Pool should contain expense2");
  }

  @Test
  void testDefensiveCopyOfUsers() {
    List<User> originalUsers = pool.getUsers();
    User user3 = new User("3", "Charlie");

    // Modify the returned list
    originalUsers.add(user3);

    // Original pool should be unchanged
    assertEquals(2, pool.getUsers().size(), "Pool users should not be affected by modifying returned list");
  }

  @Test
  void testDefensiveCopyOfExpenses() {
    List<Expense> originalExpenses = pool.getExpenses();
    User paidBy = user1;
    List<User> participants = List.of(user1, user2);
    Expense expense = new Expense("exp1", "Test", 25.0, paidBy, participants);

    // Modify the returned list
    originalExpenses.add(expense);

    // Original pool should be unchanged
    assertEquals(0, pool.getExpenses().size(), "Pool expenses should not be affected by modifying returned list");
  }
}
