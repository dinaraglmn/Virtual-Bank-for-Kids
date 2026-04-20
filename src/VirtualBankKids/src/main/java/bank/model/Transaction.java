package bank.model;

import java.time.LocalDateTime;

public class Transaction {
    private String type; // "DEPOSIT" or "WITHDRAW"
    private double amount;
    private LocalDateTime timestamp;

    // Needed for Gson
    public Transaction() {}

    public Transaction(String type, double amount) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}