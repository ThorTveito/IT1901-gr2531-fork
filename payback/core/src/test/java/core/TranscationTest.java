/**
 * AI: Claude Sonnet 3.5 used for test generation.
 * Quality control: Code reviewed and all tests verified to pass.
 */

package core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Transaction} class.
 *
 * <p>Verifies correct construction, validation, and accessor methods for Transaction objects.
 * Covers edge cases such as zero/negative amounts and invalid sender/receiver.
 */
public class TranscationTest {
  
  private User user1;
  private User user2;
  private User user3;
  
  @BeforeEach
  void setUp() {
    user1 = new User("1", "Alice");
    user2 = new User("2", "Bob");
    user3 = new User("3", "Charlie");
  }
  
  @Test
  void testValidTransactionCreation() {
    Transaction transaction = new Transaction(user1, user2, 50.0);
    
    assertEquals(user1, transaction.getSender());
    assertEquals(user2, transaction.getReceiver());
    assertEquals(50.0, transaction.getAmount());
  }
  
  @Test
  void testZeroAmountTransaction() {
    // Zero amount should be valid
    Transaction transaction = new Transaction(user1, user2, 0.0);
    assertEquals(0.0, transaction.getAmount());
  }
  
  @Test
  void testConstructorValidation() {
    // Test null sender
    assertThrows(IllegalArgumentException.class, () -> 
        new Transaction(null, user2, 50.0));
    
    // Test null receiver
    assertThrows(IllegalArgumentException.class, () -> 
        new Transaction(user1, null, 50.0));
    
    // Test negative amount
    assertThrows(IllegalArgumentException.class, () -> 
        new Transaction(user1, user2, -10.0));
    
    // Test same user as sender and receiver
    assertThrows(IllegalArgumentException.class, () -> 
        new Transaction(user1, user1, 50.0));
  }
  
  @Test
  void testSameUserDifferentInstances() {
    // Create two User objects with same ID and name
    User sender = new User("1", "Alice");
    User receiver = new User("1", "Alice");
    
    // Since User class doesn't override equals(), these are different object instances
    // So this should NOT throw an exception (they are different objects in memory)
    assertDoesNotThrow(() -> new Transaction(sender, receiver, 50.0));
  }
  
  @Test
  void testDifferentUsersWithSameId() {
    User sender = new User("1", "Alice");
    User receiver = new User("1", "Bob"); // Same ID, different name
    
    // Since User class doesn't override equals(), these are different object instances
    // So this should NOT throw an exception
    assertDoesNotThrow(() -> new Transaction(sender, receiver, 50.0));
  }
  
  @Test
  void testGettersReturnCorrectValues() {
    Transaction transaction = new Transaction(user2, user3, 75.5);
    
    assertSame(user2, transaction.getSender());
    assertSame(user3, transaction.getReceiver());
    assertEquals(75.5, transaction.getAmount());
  }
  
  @Test
  void testLargeAmount() {
    double largeAmount = 999999.99;
    Transaction transaction = new Transaction(user1, user2, largeAmount);
    assertEquals(largeAmount, transaction.getAmount());
  }
  
  @Test
  void testMultipleTransactionsBetweenSameUsers() {
    // Should be able to create multiple transactions between same users
    Transaction transaction1 = new Transaction(user1, user2, 25.0);
    Transaction transaction2 = new Transaction(user1, user2, 75.0);
    Transaction transaction3 = new Transaction(user2, user1, 50.0); // Reverse direction
    
    assertEquals(25.0, transaction1.getAmount());
    assertEquals(75.0, transaction2.getAmount());
    assertEquals(50.0, transaction3.getAmount());
    
    // Verify direction is correct
    assertEquals(user1, transaction3.getReceiver());
    assertEquals(user2, transaction3.getSender());
  }
}
