package com.wallet.model;

public class Account {
    private int id;
    private String name;
    private double balance;
    private String email;

    public Account(int id, String name, double balance, String email) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.email = email;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getBalance() { return balance; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return id + " | " + name + " | " + balance + " | " + email;
    }
}