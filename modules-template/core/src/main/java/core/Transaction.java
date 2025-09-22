package core;

public class Transaction {
    private User sender;
    private User receiver;
    private double amount;

    public Transaction(User sender, User receiver, double amount) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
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
}
