package core;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an expense that can be shared among multiple users in a pool.
 * An expense has an amount that was paid by one user but can be split among participants.
 */
public class Expense{
  private String id;
  private String name;
  private double amount;
  private User paidBy;
  private List<User> participants;
  
  /**
   * Creates a new expense with the specified details.
   * 
   * @param id unique identifier for the expense
   * @param name descriptive name of the expense
   * @param amount the total amount of the expense
   * @param paidBy the user who paid for this expense
   * @param participants list of users who will share this expense
   * @throws IllegalArgumentException if id/name is null/blank, amount is negative,
   *                                  paidBy is null, or participants is null/empty
   */
  public Expense(String id, String name, double amount, User paidBy, List<User> participants) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Expense ID cannot be null or blank");
    }
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Expense name cannot be null or blank");
    }
    if (amount < 0) {
      throw new IllegalArgumentException("Amount cannot be negative");
    }
    if (paidBy == null) {
      throw new IllegalArgumentException("PaidBy user cannot be null");
    }
    if (participants == null) {
      throw new IllegalArgumentException("Participants list cannot be null");
    }
    if (participants.isEmpty()) {
      throw new IllegalArgumentException("Participants list cannot be empty");
    }
    
    this.id = id;
    this.name = name;
    this.amount = amount;
    this.paidBy = paidBy;
    this.participants = new ArrayList<>(participants);
  }

  /**
   * Default constructor for Jackson deserialization.
   */
  public Expense() {
    this.participants = new ArrayList<>();
  }

  public String getId() {
    return id;
  }
  public String getName() {
    return name;
  }
  public double getAmount() {
    return amount;
  }
  public User getPaidBy() {
    return paidBy;
  }
  public List<User> getParticipants() {
    return new ArrayList<>(participants);
  }

  /**
   * Sets the id of this expense.
   * 
   * @param id the new expense id
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Sets the name/description of this expense.
   * 
   * @param name the new expense name
   * @throws IllegalArgumentException if name is null or blank
   */
  public void setName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Expense name cannot be null or blank");
    }
    this.name = name;
  }

  /**
   * Sets the total amount of this expense.
   * 
   * @param amount the new expense amount
   * @throws IllegalArgumentException if amount is negative
   */
  public void setAmount(double amount) {
    if (amount < 0) {
      throw new IllegalArgumentException("Amount cannot be negative");
    }
    this.amount = amount;
  }

  /**
   * Sets the user who paid for this expense.
   * 
   * @param paidBy the user who paid
   * @throws IllegalArgumentException if paidBy is null
   */
  public void setPaidBy(User paidBy) {
    if (paidBy == null) {
      throw new IllegalArgumentException("PaidBy user cannot be null");
    }
    this.paidBy = paidBy;
  }

  /**
   * Sets the list of users participating in this expense.
   * 
   * @param participants the new list of participants
   * @throws IllegalArgumentException if participants is null or empty
   */
  public void setParticipants(List<User> participants) {
    if (participants == null) {
      throw new IllegalArgumentException("Participants list cannot be null");
    }
    if (participants.isEmpty()) {
      throw new IllegalArgumentException("Participants list cannot be empty");
    }
    this.participants = new ArrayList<>(participants);
  }

  /**
   * Adds a user to the participants list if not already present.
   * 
   * @param user the user to add as a participant
   * @throws IllegalArgumentException if user is null
   */
  public void addParticipant(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User cannot be null");
    }
    if(!participants.contains(user)) {
      participants.add(user);
    }
  }

  /**
   * Removes a user from the participants list if present.
   * At least one participant must remain in the expense.
   * 
   * @param user the user to remove from participants
   * @throws IllegalArgumentException if user is null or if removing would leave no participants
   */
  public void removeParticipant(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User cannot be null");
    }
    if (participants.size() <= 1) {
      throw new IllegalArgumentException("Cannot remove participant - at least one participant must remain");
    }
    if(participants.contains(user)) {
      participants.remove(user);
    }
  }

}
