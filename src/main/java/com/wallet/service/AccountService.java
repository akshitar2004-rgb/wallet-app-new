package com.wallet.service;

import com.wallet.dao.TransactionDAO;
import com.wallet.pool.SimpleConnectionPool;

public class AccountService {

    private final TransactionDAO transactionDAO;

    public AccountService(SimpleConnectionPool pool) {
        this.transactionDAO = new TransactionDAO(pool);
    }

    public void createAccount(String name, String email, double balance) {
        transactionDAO.createAccount(name, email, balance);
    }

    public void viewAccounts() {
        transactionDAO.viewAccounts();
    }

    public void transfer(int fromId, int toId, double amount) {
        transactionDAO.transfer(fromId, toId, amount);
    }

    public void deposit(int accountId, double amount) {
        transactionDAO.deposit(accountId, amount);
    }

    public void withdraw(int accountId, double amount) {
        transactionDAO.withdraw(accountId, amount);
    }
}