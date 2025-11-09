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
        User mostDebt = Collections
            .max(debtors.entrySet(), Map.Entry.comparingByValue())
            .getKey();

        User mostCredit = Collections
            .max(creditors.entrySet(), Map.Entry.comparingByValue())
            .getKey();

        double debtAmount = debtors.get(mostDebt);
        double creditAmount = creditors.get(mostCredit);

        double amount = Math.min(debtAmount, creditAmount);

        if (!mostDebt.getId().equals(mostCredit.getId())) {
            transactions.add(new Transaction(mostDebt, mostCredit, amount));
        }

        double remainingDebt = debtAmount - amount;
        double remainingCredit = creditAmount - amount;

        if (Math.abs(remainingDebt) < 0.01) {
            debtors.remove(mostDebt);
        } else {
            debtors.put(mostDebt, remainingDebt);
        }

        if (Math.abs(remainingCredit) < 0.01) {
            creditors.remove(mostCredit);
        } else {
            creditors.put(mostCredit, remainingCredit);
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
    HashMap<User, Double> userBalances = new HashMap<>();

    for (Expense expense : poolToSettle.getExpenses()) {
        List<User> participants = expense.getParticipants();
        User paidBy = expense.getPaidBy();
        double amount = expense.getAmount();
        double sharePerPerson = amount / participants.size();

        for (User participant : participants) {
            userBalances
            .put(participant, userBalances.getOrDefault(participant, 0.0) - sharePerPerson);
        }

        userBalances.put(paidBy, userBalances.getOrDefault(paidBy, 0.0) + amount);
    }

    for (Map.Entry<User, Double> entry : userBalances.entrySet()) {
        User user = entry.getKey();
        double balance = entry.getValue();

        if (Math.abs(balance) < 0.01) {
            continue;
        }

        if (balance > 0) {
          creditors.put(user, balance);
        } else {
          debtors.put(user, -balance);
        }
    }
  }
}
