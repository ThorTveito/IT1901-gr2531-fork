package core;

/**
 * Represents a financial transaction between two users.
 * A transaction records the transfer of money from a sender to a receiver.
 */
public class Transaction {
    private User sender;
    private User receiver;
    private double amount;

    /**
     * Creates a new transaction between two users.
     * 
     * @param sender the user sending the money
     * @param receiver the user receiving the money  
     * @param amount the amount of money being transferred
     * @throws IllegalArgumentException if sender or receiver is null, if amount is negative,
     *                                  or if sender and receiver are the same user
     */
    public Transaction(User sender, User receiver, double amount) {
        if (sender == null) {
            throw new IllegalArgumentException("Sender cannot be null");
        }
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver cannot be null");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (sender.equals(receiver)) {
            throw new IllegalArgumentException("Sender and receiver cannot be the same user");
        }
        
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
    }

    /**
     * Default constructor for Jackson deserialization.
     */
    public Transaction() {
    }

    public User getSender() {
        return sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public double getAmount() {
        return amount;
    }



    /**
     * Sets the sender for Jackson deserialization.
     */
    public void setSender(User sender) {
        this.sender = sender;
    }

    /**
     * Sets the receiver for Jackson deserialization.'
     */
    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    /**
     * Sets the amount for Jackson deserialization.
     */
    public void setAmount(double amount) {
        this.amount = amount;
    }
}
