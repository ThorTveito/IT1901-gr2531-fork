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
  private boolean isActive;

  /**
   * Constructor for creating a new Pool.
   *
   * @param id unique identifier for the pool
   * @param name name of the pool
   * @param users list of users participating in the pool
   * 
   */
  public Pool(String id, String name, List<User> users) {
    this.id = id;
    this.name = name;
    this.users = new ArrayList<>(users);
    this.expenses = new ArrayList<>();
    this.isActive = true; // new pool is true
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

  public void setId(String id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  /**
   * Adds a user to this pool.
   *
   * @param user the user to add to this pool
   */
  public void addUser(User user) {
    this.users.add(user);
  }

  /**
   * Adds an expense to this pool.
   *
   * @param expense the expense to add to this pool
   */
  public void addExpense(Expense expense) {
    this.expenses.add(expense);
  }

  public boolean isIsActive() {
    return isActive;
  }

  public void setIsActive(boolean isActive) {
    this.isActive = isActive;
  }

}
