package com.example.iptfinalproject;

import java.util.ArrayList;

public class TransactionGroup {
    private String sessionId;
    private String type;
    private ArrayList<Transaction> transactions;
    private double totalAmount;

    public TransactionGroup(String sessionId, String type) {
        this.sessionId = sessionId;
        this.type = type;
        this.transactions = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        totalAmount += transaction.getAmount();
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    public String getType() {
        return type;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
    public String getSessionId() {
        return sessionId;
    }
}