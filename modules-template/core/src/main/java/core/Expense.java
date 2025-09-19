package core;

import java.util.ArrayList;
import java.util.List;

/** 
 * Represents a new expense.
 */
public class Expense {
  private String id;
  private String name;
  private double amount;
  private User paidBy;
  private List<User> participants;


  /**
   * Constructor for creating a new Expense.
   *
   * @param id - unique identifier of the expense
   * @param name - name or description of the expense
   * @param amount - total amount of the expense
   * @param paidBy - the user who paid for the expense
   * @param participants - list of participants who should be included in the settlement
   */
  public Expense(String id, String name, double amount, User paidBy, List<User> participants) {
    this.id = id;
    this.name = name;
    this.amount = amount;
    this.paidBy = paidBy;
    this.participants = new ArrayList<>(participants);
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

  public void setName(String name) {
    this.name = name;
  }

  public void setAmount(double amount) {
    this.amount = amount;
  }

  public void setPaidBy(User paidBy) {
    this.paidBy = paidBy;
  }

  public void setParticipants(List<User> participants) {
    this.participants = new ArrayList<>(participants);
  }

  /**
   * Adds a participant to this expense if they are not already included.
   *
   * @param user the user to add as a participant
   */
  public void addParticipant(User user) {
    if (!participants.contains(user)) {
      participants.add(user);
    }
  }

  /**
   * Removes a participant from this expense if they are currently included.
   *
   * @param user the user to remove from participants
   */
  public void removeParticipant(User user) {
    if (participants.contains(user)) {
      participants.remove(user);
    }
  }

}
