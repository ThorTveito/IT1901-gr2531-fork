/**
 * AI: Claude Sonnet 3.5 used for comprehensive file I/O test generation.
 * Quality control: Code reviewed, debugged, and all 14 tests verified to pass.
 */
package core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FileHandlerTest {

  private User user1;
  private User user2;
  private User user3;
  private Pool pool1;
  private Pool pool2;
  private final Path dataFile = Path.of("data", "Active_pools.json");

  @BeforeEach
  void setUp() throws IOException {
    user1 = new User("1", "Alice");
    user2 = new User("2", "Bob");
    user3 = new User("3", "Charlie");

    // Create pools for testing
    pool1 = new Pool("pool1", "Vacation Pool", Arrays.asList(user1, user2));
    pool2 = new Pool("pool2", "Dinner Pool", Arrays.asList(user2, user3));
    
    // Clean up any existing test data
    cleanUpTestData();
  }

  @AfterEach
  void tearDown() throws IOException {
    // Clean up test data after each test
    cleanUpTestData();
  }
  
  private void cleanUpTestData() throws IOException {
    if (Files.exists(dataFile)) {
      Files.delete(dataFile);
    }
    Path dataDir = dataFile.getParent();
    if (Files.exists(dataDir) && Files.list(dataDir).findAny().isEmpty()) {
      Files.delete(dataDir);
    }
  }

  @Test
  void testSavePoolCreatesDirectoryAndFile() throws IOException {
    // Test that saving a pool creates the necessary directory structure
    FileHandler.savePool(pool1);

    Path dataDir = Path.of("data");
    Path jsonFile = dataFile;

    assertTrue(Files.exists(dataDir), "Data directory should be created");
    assertTrue(Files.exists(jsonFile), "JSON file should be created");
  }

  @Test
  void testSaveSinglePool() throws IOException {
    FileHandler.savePool(pool1);

    List<Pool> loadedPools = FileHandler.loadPools();
    assertEquals(1, loadedPools.size());

    Pool loadedPool = loadedPools.get(0);
    assertEquals("pool1", loadedPool.getId());
    assertEquals("Vacation Pool", loadedPool.getName());
    assertEquals(2, loadedPool.getUsers().size());
  }

  @Test
  void testSaveMultiplePools() throws IOException {
    FileHandler.savePool(pool1);
    FileHandler.savePool(pool2);

    List<Pool> loadedPools = FileHandler.loadPools();
    assertEquals(2, loadedPools.size());

    // Verify both pools are saved correctly
    Pool firstPool = loadedPools.get(0);
    Pool secondPool = loadedPools.get(1);

    assertEquals("pool1", firstPool.getId());
    assertEquals("pool2", secondPool.getId());
  }

  @Test
  void testSavePoolWithExpenses() throws IOException {
    // Add expenses to the pool
    Expense expense1 = new Expense("exp1", "Hotel", 200.0, user1, Arrays.asList(user1, user2));
    Expense expense2 = new Expense("exp2", "Food", 80.0, user2, Arrays.asList(user1, user2));

    pool1.addExpense(expense1);
    pool1.addExpense(expense2);

    FileHandler.savePool(pool1);

    List<Pool> loadedPools = FileHandler.loadPools();
    assertEquals(1, loadedPools.size());

    Pool loadedPool = loadedPools.get(0);
    assertEquals(2, loadedPool.getExpenses().size());

    List<Expense> expenses = loadedPool.getExpenses();
    assertEquals("exp1", expenses.get(0).getId());
    assertEquals("Hotel", expenses.get(0).getName());
    assertEquals(200.0, expenses.get(0).getAmount());
    assertEquals("Alice", expenses.get(0).getPaidBy().getName());

    assertEquals("exp2", expenses.get(1).getId());
    assertEquals("Food", expenses.get(1).getName());
    assertEquals(80.0, expenses.get(1).getAmount());
    assertEquals("Bob", expenses.get(1).getPaidBy().getName());
  }

  @Test
  void testSaveNullPool() {
    assertThrows(IllegalArgumentException.class, () -> {
      FileHandler.savePool(null);
    });
  }

  @Test
  void testLoadPoolsFromEmptyFile() throws IOException {
    // Create empty data directory
    Files.createDirectories(Path.of("data"));

    List<Pool> pools = FileHandler.loadPools();
    assertTrue(pools.isEmpty());
  }

  @Test
  void testLoadPoolsWhenFileDoesNotExist() throws IOException {
    List<Pool> pools = FileHandler.loadPools();
    assertTrue(pools.isEmpty());
  }

  @Test
  void testLoadPoolsFromEmptyJsonArray() throws IOException {
    // Create file with empty JSON array
    Path dataDir = Path.of("data");
    Files.createDirectories(dataDir);
    Files.write(dataFile, "[]".getBytes());

    List<Pool> pools = FileHandler.loadPools();
    assertTrue(pools.isEmpty());
  }

  @Test
  void testSaveAndLoadPoolWithSpecialCharacters() throws IOException {
    User specialUser = new User("special-id", "Åse Øyvind");
    Pool specialPool = new Pool("pool-special", "Pool with Special: Characters!", Arrays.asList(specialUser));

    FileHandler.savePool(specialPool);

    List<Pool> loadedPools = FileHandler.loadPools();
    assertEquals(1, loadedPools.size());

    Pool loadedPool = loadedPools.get(0);
    assertEquals("pool-special", loadedPool.getId());
    assertEquals("Pool with Special: Characters!", loadedPool.getName());
    assertEquals("Åse Øyvind", loadedPool.getUsers().get(0).getName());
  }

  @Test
  void testSaveAndLoadEmptyPool() throws IOException {
    Pool emptyPool = new Pool("empty", "Empty Pool", new ArrayList<>());

    FileHandler.savePool(emptyPool);

    List<Pool> loadedPools = FileHandler.loadPools();
    assertEquals(1, loadedPools.size());

    Pool loadedPool = loadedPools.get(0);
    assertEquals("empty", loadedPool.getId());
    assertEquals("Empty Pool", loadedPool.getName());
    assertTrue(loadedPool.getUsers().isEmpty());
    assertTrue(loadedPool.getExpenses().isEmpty());
  }

  @Test
  void testSaveAndLoadPoolWithZeroAmountExpense() throws IOException {
    Expense zeroExpense = new Expense("zero", "Free Event", 0.0, user1, Arrays.asList(user1, user2));
    pool1.addExpense(zeroExpense);

    FileHandler.savePool(pool1);

    List<Pool> loadedPools = FileHandler.loadPools();
    Pool loadedPool = loadedPools.get(0);

    assertEquals(1, loadedPool.getExpenses().size());
    assertEquals(0.0, loadedPool.getExpenses().get(0).getAmount());
  }

  @Test
  void testMultipleSaveAndLoadOperations() throws IOException {
    // Save first pool
    FileHandler.savePool(pool1);
    List<Pool> firstLoad = FileHandler.loadPools();
    assertEquals(1, firstLoad.size());

    // Save second pool
    FileHandler.savePool(pool2);
    List<Pool> secondLoad = FileHandler.loadPools();
    assertEquals(2, secondLoad.size());

    // Verify both pools are still there
    boolean foundPool1 = false, foundPool2 = false;
    for (Pool pool : secondLoad) {
      if ("pool1".equals(pool.getId()))
        foundPool1 = true;
      if ("pool2".equals(pool.getId()))
        foundPool2 = true;
    }
    assertTrue(foundPool1 && foundPool2);
  }

  @Test
  void testUserConsistencyAfterSaveAndLoad() throws IOException {
    FileHandler.savePool(pool1);

    List<Pool> loadedPools = FileHandler.loadPools();
    Pool loadedPool = loadedPools.get(0);

    List<User> originalUsers = pool1.getUsers();
    List<User> loadedUsers = loadedPool.getUsers();

    assertEquals(originalUsers.size(), loadedUsers.size());

    for (int i = 0; i < originalUsers.size(); i++) {
      User original = originalUsers.get(i);
      User loaded = loadedUsers.get(i);
      assertEquals(original.getId(), loaded.getId());
      assertEquals(original.getName(), loaded.getName());
    }
  }

  @Test
  void testLargeAmountExpense() throws IOException {
    Expense largeExpense = new Expense("large", "Expensive Item", 999999.99, user1, Arrays.asList(user1, user2));
    pool1.addExpense(largeExpense);

    FileHandler.savePool(pool1);

    List<Pool> loadedPools = FileHandler.loadPools();
    Pool loadedPool = loadedPools.get(0);

    assertEquals(999999.99, loadedPool.getExpenses().get(0).getAmount());
  }
}
