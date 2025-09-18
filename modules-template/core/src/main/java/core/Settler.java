package core;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Settler {
  
  private Pool poolToSettle;
  private HashMap<User, Double> creditors;
  private HashMap<User, Double> debtors;
  private List<Transaction> transactions;
  
  public Settler(Pool poolToSettle) {
    this.poolToSettle = poolToSettle;
    this.creditors = new HashMap<>();
    this.debtors = new HashMap<>();
    this.transactions = new ArrayList<>();
  }

  // Handles the logic of who should pay who
  public ArrayList<Transaction> settle(){
    calculate();
    // TODO: Implement the logic of who should pay who. 

    // Go through the list while there are still debtors or creditors left.
    while (!creditors.isEmpty() && !debtors.isEmpty()) {
      
      // find the person with most debt and most credit
      User mostDebt = Collections.max(debtors.entrySet(), Map.Entry.comparingByValue()).getKey();
      User mostCredit = Collections.min(creditors.entrySet(), Map.Entry.comparingByValue()).getKey();

      //settle between them as much as possible
      
      //update their balances
      //find out which balance turned 0 and remove user from the lists.

    }
    return new ArrayList<>(transactions);
  }
    
  // Calculates the amount each user is owed or owes.
  private void calculate(){
    HashMap<User, Double> userOwns = new HashMap<>(); // Positive num = owes, Negative num = is owed.

    // Goes through each expense to calculate the userOwns hashmap.
    for (Expense expense : poolToSettle.getExpenses()) {

      
      List<User> participants = expense.getParticipants();
      User paidBy = expense.getPaidBy();
      Double amount = expense.getAmount();

      // Subtracts the amount the user who paid is owed. This includes also the cases where it self is included
      // as a participant. Logic later will pick this up.
      userOwns.put(paidBy, userOwns.getOrDefault(paidBy, 0.0) - amount);

      // Iterates through the lists of participants and divideds the amount equally on the users.
      for(User participant : participants){
        userOwns.put(participant, userOwns.getOrDefault(participant, 0.0) + (amount / (participants.size())));
      }
    }

    // Initialize the creditors and debtors
    for (Map.Entry<User, Double> en : userOwns.entrySet()) {
        User key = en.getKey();
        Double val = en.getValue();

        if(val > 0) {
          debtors.put(key, val); // If positive, user is in debt
        }
        
        if(val < 0) {
          creditors.put(key,val); // If negative, user is a creditor
        }
    }
  }
}
