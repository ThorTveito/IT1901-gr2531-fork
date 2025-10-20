package core;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a pool for sharing expenses among a group of users. A pool
 * contains users and their associated expenses.
 */
public class Pool {
  private String id;
  private String name;
  private List<User> users;
  private List<Expense> expenses;
  private List<Transaction> transactions;
  private boolean isActive;

  /**
   * Constructor for creating a new Pool.
   *
   * @param id unique identifier for the pool
   * @param name name of the pool
   * @param users list of users participating in the pool
   * @throws IllegalArgumentException if id or name is null/blank, or if users list is null
   */
  public Pool(String id, String name, List<User> users) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Pool ID cannot be null or blank");
    }
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Pool name cannot be null or blank");
    }
    if (users == null) {
      throw new IllegalArgumentException("Users list cannot be null");
    }
    
    this.id = id;
    this.name = name;
    this.users = new ArrayList<>(users);
    this.expenses = new ArrayList<>();
    this.transactions = new ArrayList<>();
    this.isActive = true; // new pool is true
  }

  /**
   * Default constructor for Jackson deserialization.
   */
  public Pool() {
    this.users = new ArrayList<>();
    this.expenses = new ArrayList<>();
    this.transactions = new ArrayList<>();
    this.isActive = true;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<User> getUsers() {
    return new ArrayList<>(users); // Defensive copies
  }

  public List<Expense> getExpenses() {
    return new ArrayList<>(expenses); // Defensive copies
  }

  public List<Transaction> getTransactions() {
    return new ArrayList<>(transactions); // Defensive copies
  }

  /**
   * Sets the unique identifier for this pool.
   * 
   * @param id the new pool ID
   * @throws IllegalArgumentException if id is null or blank
   */
  public void setId(String id) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Pool ID cannot be null or blank");
    }
    this.id = id;
  }

  /**
   * Sets the name of this pool.
   * 
   * @param name the new pool name
   * @throws IllegalArgumentException if name is null or blank
   */
  public void setName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Pool name cannot be null or blank");
    }
    this.name = name;
  }

  /**
   * Adds a user to this pool.
   *
   * @param user the user to add to this pool
   * @throws IllegalArgumentException if user is null
   */
  public void addUser(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User cannot be null");
    }
    this.users.add(user);
    updateTransactions();
  }

  /**
   * Adds an expense to this pool.
   *
   * @param expense the expense to add to this pool
   * @throws IllegalArgumentException if expense is null
   */
  public void addExpense(Expense expense) {
    if (expense == null) {
      throw new IllegalArgumentException("Expense cannot be null");
    }
    this.expenses.add(expense);
    updateTransactions();
  }

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean isActive) {
    this.isActive = isActive;
  }

  /**
   * Sets the list of users in this pool.
   * 
   * @param users the new list of users
   * @throws IllegalArgumentException if users is null
   */
  public void setUsers(List<User> users) {
    if (users == null) {
      throw new IllegalArgumentException("Users list cannot be null");
    }
    this.users = new ArrayList<>(users);
  }

  /**
   * Sets the list of expenses in this pool.
   * 
   * @param expenses the new list of expenses
   * @throws IllegalArgumentException if expenses is null
   */
  public void setExpenses(List<Expense> expenses) {
    if (expenses == null) {
      throw new IllegalArgumentException("Expenses list cannot be null");
    }
    this.expenses = new ArrayList<>(expenses);
  }

  /**
   * Sets the list of transactions in this pool.
   * 
   * @param transactions the new list of transactions
   * @throws IllegalArgumentException if transactions is null
   */
  public void setTransactions(List<Transaction> transactions) {
    if (transactions == null) {
      throw new IllegalArgumentException("Transactions list cannot be null");
    }
    this.transactions = new ArrayList<>(transactions);
  }

  /**
   * Updates the transactions list by recalculating settlements from current expenses.
   * This method uses the Settler class to calculate who owes money to whom.
   */
  private void updateTransactions() {
    if (expenses.isEmpty()) {
      this.transactions.clear();
      return;
    }
    
    Settler settler = new Settler(this);
    this.transactions = settler.settle();
  }

}
