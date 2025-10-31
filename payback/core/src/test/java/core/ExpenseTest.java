
/**
 * AI: Claude Sonnet 3.5 used for comprehensive test generation.
 * Quality control: Code reviewed and all tests verified to pass.
 */

package core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Expense} class.
 *
 * <p>Verifies correct construction, validation, and participant logic for Expense objects.
 * Covers edge cases for invalid input, participant management, and amount handling.
 */
public class ExpenseTest {

  private User user1;
  private User user2;
  private User user3;
  private List<User> participants;

  @BeforeEach
  void setUp() {
    user1 = new User("1", "Alice");
    user2 = new User("2", "Bob");
    user3 = new User("3", "Charlie");
    participants = Arrays.asList(user1, user2);
  }

  @Test
  void testValidExpenseCreation() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    assertEquals("exp1", expense.getId());
    assertEquals("Dinner", expense.getName());
    assertEquals(100.0, expense.getAmount());
    assertEquals(user1, expense.getPaidBy());
    assertEquals(2, expense.getParticipants().size());
    assertTrue(expense.getParticipants().contains(user1));
    assertTrue(expense.getParticipants().contains(user2));
  }

  @Test
  void testConstructorValidation() {
    // Test null id
    assertThrows(IllegalArgumentException.class, () -> new Expense(null, "Dinner", 100.0, user1, participants));

    // Test blank id
    assertThrows(IllegalArgumentException.class, () -> new Expense("", "Dinner", 100.0, user1, participants));

    // Test null name
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", null, 100.0, user1, participants));

    // Test blank name
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", "", 100.0, user1, participants));

    // Test negative amount
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", "Dinner", -10.0, user1, participants));

    // Test null paidBy
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", "Dinner", 100.0, null, participants));

    // Test null participants
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", "Dinner", 100.0, user1, null));

    // Test empty participants
    assertThrows(IllegalArgumentException.class, () -> new Expense("exp1", "Dinner", 100.0, user1, new ArrayList<>()));
  }

  @Test
  void testZeroAmountIsValid() {
    assertDoesNotThrow(() -> new Expense("exp1", "Free event", 0.0, user1, participants));
  }

  @Test
  void testGettersReturnCopies() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    // Verify that getParticipants returns a copy (modifying it shouldn't affect
    // original)
    List<User> returnedParticipants = expense.getParticipants();
    returnedParticipants.add(user3);
    assertEquals(2, expense.getParticipants().size()); // Original should be unchanged
  }

  @Test
  void testSetName() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    expense.setName("Lunch");
    assertEquals("Lunch", expense.getName());

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.setName(null));
    assertThrows(IllegalArgumentException.class, () -> expense.setName(""));
    assertThrows(IllegalArgumentException.class, () -> expense.setName("   "));
  }

  @Test
  void testSetAmount() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    expense.setAmount(150.0);
    assertEquals(150.0, expense.getAmount());

    expense.setAmount(0.0);
    assertEquals(0.0, expense.getAmount());

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.setAmount(-1.0));
  }

  @Test
  void testSetPaidBy() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    expense.setPaidBy(user2);
    assertEquals(user2, expense.getPaidBy());

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.setPaidBy(null));
  }

  @Test
  void testSetParticipants() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    List<User> newParticipants = new ArrayList<>(Arrays.asList(user1, user2, user3));
    expense.setParticipants(newParticipants);
    assertEquals(3, expense.getParticipants().size());
    assertTrue(expense.getParticipants().contains(user3));

    // Verify it's a copy - modifying original list shouldn't affect expense
    newParticipants.clear();
    assertEquals(3, expense.getParticipants().size());

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.setParticipants(null));
    assertThrows(IllegalArgumentException.class, () -> expense.setParticipants(new ArrayList<>()));
  }

  @Test
  void testAddParticipant() {
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, participants);

    expense.addParticipant(user3);
    assertEquals(3, expense.getParticipants().size());
    assertTrue(expense.getParticipants().contains(user3));

    // Adding same user again should not increase size
    expense.addParticipant(user3);
    assertEquals(3, expense.getParticipants().size());

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.addParticipant(null));
  }

  @Test
  void testRemoveParticipant() {
    List<User> threeParticipants = Arrays.asList(user1, user2, user3);
    Expense expense = new Expense("exp1", "Dinner", 100.0, user1, threeParticipants);

    expense.removeParticipant(user3);
    assertEquals(2, expense.getParticipants().size());
    assertFalse(expense.getParticipants().contains(user3));

    // Removing non-existent user should not change size
    expense.removeParticipant(user3);
    assertEquals(2, expense.getParticipants().size());

    // Cannot remove when only one participant left
    expense.removeParticipant(user2);
    assertEquals(1, expense.getParticipants().size());
    assertThrows(IllegalArgumentException.class, () -> expense.removeParticipant(user1));

    // Test validation
    assertThrows(IllegalArgumentException.class, () -> expense.removeParticipant(null));
  }

}
