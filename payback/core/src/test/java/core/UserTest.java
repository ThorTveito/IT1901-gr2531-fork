/**
 * AI: Claude Sonnet 3.5 used for test generation. 
 * Quality control: Code reviewed and all tests verified to pass.
 */

package core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link User} class.
 *
 * <p>Verifies correct construction, validation, and accessor methods for User objects.
 */
public class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("123", "John Doe");
    }

    @Test
    void testValidUserConstructor() {
        assertNotNull(user, "User should not be null");
        assertEquals("123", user.getId(), "User ID should be set correctly");
        assertEquals("John Doe", user.getName(), "User name should be set correctly");
    }

    @Test
    void testGetId() {
        assertEquals("123", user.getId(), "getId should return correct ID");
    }

    @Test
    void testGetName() {
        assertEquals("John Doe", user.getName(), "getName should return correct name");
    }

    @Test
    void testConstructorWithNullId() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User(null, "Valid Name"),
            "Constructor should throw IllegalArgumentException for null ID"
        );
        assertEquals("Id cannot be null or blank", exception.getMessage());
    }

    @Test
    void testConstructorWithBlankId() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User("", "Valid Name"),
            "Constructor should throw IllegalArgumentException for blank ID"
        );
        assertEquals("Id cannot be null or blank", exception.getMessage());
    }

    @Test
    void testConstructorWithWhitespaceOnlyId() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User("   ", "Valid Name"),
            "Constructor should throw IllegalArgumentException for whitespace-only ID"
        );
        assertEquals("Id cannot be null or blank", exception.getMessage());
    }

    @Test
    void testConstructorWithNullName() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User("123", null),
            "Constructor should throw IllegalArgumentException for null name"
        );
        assertEquals("Name cannot be null or blank", exception.getMessage());
    }

    @Test
    void testConstructorWithBlankName() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User("123", ""),
            "Constructor should throw IllegalArgumentException for blank name"
        );
        assertEquals("Name cannot be null or blank", exception.getMessage());
    }

    @Test
    void testConstructorWithWhitespaceOnlyName() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new User("123", "   "),
            "Constructor should throw IllegalArgumentException for whitespace-only name"
        );
        assertEquals("Name cannot be null or blank", exception.getMessage());
    }

    @Test
    void testUserWithSpecialCharacters() {
        User specialUser = new User("user@123", "Åse Øyvind");
        assertEquals("user@123", specialUser.getId(), "Special characters in ID should be preserved");
        assertEquals("Åse Øyvind", specialUser.getName(), "Special characters in name should be preserved");
    }

    @Test
    void testUserWithLongStrings() {
        String longId = "a".repeat(100);
        String longName = "b".repeat(100);
        User longUser = new User(longId, longName);
        assertEquals(longId, longUser.getId(), "Long ID should be preserved");
        assertEquals(longName, longUser.getName(), "Long name should be preserved");
    }

    @Test
    void testUserWithMinimalValidInput() {
        User minimalUser = new User("x", "y");
        assertEquals("x", minimalUser.getId(), "Single character ID should be valid");
        assertEquals("y", minimalUser.getName(), "Single character name should be valid");
    }
}
