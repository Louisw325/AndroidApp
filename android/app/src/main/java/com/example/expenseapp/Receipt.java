package com.example.expenseapp;

public class Receipt {
    private String photoPath;
    private long timestamp;
    private double amount;

    public Receipt(String photoPath, long timestamp, double amount) {
        this.photoPath = photoPath;
        this.timestamp = timestamp;
        this.amount = amount;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}