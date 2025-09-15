package core;

import java.util.ArrayList;
import java.util.List;

public class Expense{
  private String id;
  private String name;
  private double amount;
  private User paidBy;
  private List<User> participants;
  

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

  public void addParticipant(User user) {
    if(!participants.contains(user)) {
      participants.add(user);
    }
  }

  public void removeParticipant(User user) {
    if(participants.contains(user)) {
      participants.remove(user);
    }
  }

}
