package core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Settler class handles the settlement logic for expense pools. It calculates
 * who owes money to whom and generates transactions to settle all debts with
 * the minimum number of payments.
 * 
 * <p>The settlement algorithm works by:
 * <ul>
 * <li>Calculating net balances for each user (who owes vs who is owed)</li>
 * <li>Pairing the largest debtor with the largest creditor</li>
 * <li>Creating transactions to settle as much debt as possible</li>
 * <li>Repeating until all debts are settled</li>
 * </ul>
 */
public class Settler {

  private Pool poolToSettle;
  private HashMap<User, Double> creditors;
  private HashMap<User, Double> debtors;
  private List<Transaction> transactions;

  /**
   * Creates a new Settler instance for the given pool.
   *
   * @param poolToSettle the pool of expenses to be settled
   */
  public Settler(Pool poolToSettle) {
    this.poolToSettle = poolToSettle;
    this.creditors = new HashMap<>();
    this.debtors = new HashMap<>();
    this.transactions = new ArrayList<>();
  }

  /**
   * Handles the logic of who should pay who to settle all expenses in the pool.
   * 
   * <p>This method implements a greedy algorithm that minimizes the number of
   * transactions by always pairing the user with the highest debt with the user
   * owed the most money. The algorithm continues until all debts are settled.
   *
   * @return ArrayList of Transaction objects representing the settlements needed
   */
  public ArrayList<Transaction> settle() {
    calculate();

    while (!creditors.isEmpty() && !debtors.isEmpty()) {

      User mostDebt = Collections.max(debtors.entrySet(), 
          Map.Entry.comparingByValue()).getKey();
      User mostCredit = Collections.min(creditors.entrySet(), 
          Map.Entry.comparingByValue()).getKey();

      double debtAmount = debtors.get(mostDebt);
      double creditAmount = creditors.get(mostCredit);

      double amount = Math.min(debtAmount, -creditAmount);
      transactions.add(new Transaction(mostDebt, mostCredit, amount));

      debtors.put(mostDebt, debtAmount - amount);
      creditors.put(mostCredit, creditAmount + amount);

      if (debtors.get(mostDebt) == 0) {
        debtors.remove(mostDebt);
      }

      if (creditors.get(mostCredit) == 0) {
        creditors.remove(mostCredit);
      }

    }
    return new ArrayList<>(transactions);
  }

  /**
   * Calculates the amount each user is owed or owes based on pool expenses.
   * 
   * <p>This method processes all expenses in the pool to determine net balances:
   * <ul>
   * <li>Users who paid expenses are credited the full amount</li>
   * <li>All participants in an expense are debited their equal share</li>
   * <li>Net positive balances become debtors</li>
   * <li>Net negative balances become creditors</li>
   * </ul>
   * 
   * <p>The results are stored in the creditors and debtors HashMaps for use by the
   * settle() method.
   */
  private void calculate() {
    HashMap<User, Double> userOwns = new HashMap<>(); // Positive num = owes, Negative num = is owed

    for (Expense expense : poolToSettle.getExpenses()) {

      List<User> participants = expense.getParticipants();
      User paidBy = expense.getPaidBy();
      Double amount = expense.getAmount();

      userOwns.put(paidBy, userOwns.getOrDefault(paidBy, 0.0) - amount);

      for (User participant : participants) {
        userOwns.put(participant, userOwns.getOrDefault(participant, 0.0) 
            + (amount / (participants.size())));
      }
    }

    for (Map.Entry<User, Double> en : userOwns.entrySet()) {
      User key = en.getKey();
      Double val = en.getValue();

      if (val > 0) {
        debtors.put(key, val); // If positive, user is in debt
      }

      if (val < 0) {
        creditors.put(key, val); // If negative, user is a creditor
      }
    }
  }
}
