package core;

import java.util.ArrayList;
import java.util.List;

public class Pool {
  private String id;
  private String name;
  private List<User> users;
  private List<Expense> expenses;

  public Pool(String id, String name, List<User> users) {
    this.id = id;
    this.name = name;
    this.users = new ArrayList<>(users);
    this.expenses = new ArrayList<>();
  }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<User> getUsers() {
        return new ArrayList<>(users); //Defensive copies
    }

    public List<Expense> getExpenses() {
        return new ArrayList<>(expenses); //Defensive copies
    }

    public void setId(String id) {
      this.id = id;
    }

    public void setName(String name) {
      this.name = name;
    }

    public void addUser(User user) {
      this.users.add(user);
    }

    public void addExpense(Expense expense) {
      this.expenses.add(expense);
    }



}
