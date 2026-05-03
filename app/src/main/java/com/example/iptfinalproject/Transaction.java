package com.example.iptfinalproject;

public class Transaction {

    private String category;
    private String type;
    private double amount;
    private long timestamp;
    private String id;
    private String sessionId;

    public Transaction() {
    }

    public Transaction(String id, String category, String type, double amount, long timestamp, String sessionId) {
        this.id = id;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.sessionId = sessionId;
    }
    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }
    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }


    public double getAmount() {
        return amount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}