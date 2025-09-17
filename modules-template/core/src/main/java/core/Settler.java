package core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Settler {
  
  private Pool poolToSettle;
  private HashMap<User, Double> creditors;
  private HashMap<User, Double> debtors;
  // Transactions saved as a double nested list/hashmap
  private HashMap<User, List<HashMap<User,Double>>> transactions;


    public Settler(Pool poolToSettle) {
        this.poolToSettle = poolToSettle;
        this.creditors = new HashMap<>();
        this.debtors = new HashMap<>();
        this.transactions = new HashMap<>();
    }

  // Handles the logic of who should pay who
  public void settle(){
    calculate();
    // TODO: Implement the logic of who should pay who. 
  }
    
  // Calculates the amount each user is owed or owes.
  private void calculate(){
    HashMap<User, Double> userOwns = new HashMap<>(); // Positive num = owes, Negative num = is owed.

    // Goes through each expense to calculate the userOwns hashmap.
    for (Expense expense : poolToSettle.getExpenses()) {

      // Using the getters for cleaner code
      List<User> participants = expense.getParticipants();
      User paidBy = expense.getPaidBy();
      Double amount = expense.getAmount();

      // Subtracts the amount the user who paid is owed. This includes also the cases where it self is included
      // as a participant. Logic later will pick this up.
      userOwns.put(paidBy, userOwns.get(paidBy) - amount);

      // Iterates through the lists of participants and divideds the amount equally on the users.
      for(User participant : participants){
        userOwns.put(participant, userOwns.get(participant) + (amount / (participants.size())));
      }
    }

    // Initialize the creditors and debtors
    for (Map.Entry<User, Double> en : userOwns.entrySet()) {
        User key = en.getKey();
        Double val = en.getValue();

        if(val > 0) debtors.put(key, val); // If positive, user is in debt
        if(val < 0) creditors.put(key,val); // If negative, user is a creditor 
    }
  }
}
