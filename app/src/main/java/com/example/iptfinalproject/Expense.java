package com.example.iptfinalproject;

public class Expense {

    private String id;
    private String title;
    private String category;
    private double amount;

    public Expense() {
    }

    public Expense(String id, String title, String category, double amount) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public void setId(String id) {
        this.id = id;
    }
}