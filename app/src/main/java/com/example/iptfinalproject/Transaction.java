package com.example.iptfinalproject;

/**
 * Data model for a financial transaction (Income or Expense).
 */
public class Transaction {

    private String id;
    private String category;
    private String type;
    private double amount;
    private long timestamp;
    private String sessionId;

    public Transaction() {
        // Required for Firestore deserialization
    }

    public Transaction(String id, String category, String type, double amount, long timestamp, String sessionId) {
        this.id = id;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.sessionId = sessionId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}