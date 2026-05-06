package com.example.iptfinalproject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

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

    public String getDate() {
        if (transactions != null && !transactions.isEmpty()) {
            long timestamp = transactions.get(0).getTimestamp();
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
        return "";
    }

    public String getCategory() {
        if (transactions != null && !transactions.isEmpty()) {
            return transactions.get(0).getCategory();
        }
        return "Unknown";
    }
}