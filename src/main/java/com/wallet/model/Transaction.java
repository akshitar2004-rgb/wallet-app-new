package com.wallet.model;

import java.sql.Timestamp;

public class Transaction {
    private int id;
    private int fromAccountId;
    private int toAccountId;
    private String type; // DEPOSIT, WITHDRAW, TRANSFER
    private double amount;
    private Timestamp createdAt;

    public Transaction(int id, int fromAccountId, int toAccountId, String type, double amount, Timestamp createdAt) {
        this.id = id;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getFromAccountId() {
        return fromAccountId;
    }

    public int getToAccountId() {
        return toAccountId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", fromAccountId=" + fromAccountId +
                ", toAccountId=" + toAccountId +
                ", type='" + type + '\'' +
                ", amount=" + amount +
                ", createdAt=" + createdAt +
                '}';
    }
}