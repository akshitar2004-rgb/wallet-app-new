package com.wallet.service;

import com.wallet.dao.TransactionDAO;
import com.wallet.model.Transaction;
import com.wallet.pool.SimpleConnectionPool;

import java.sql.Timestamp;
import java.util.List;

public class TransactionService {

    private final TransactionDAO transactionDAO;

    public TransactionService(SimpleConnectionPool pool) {
        this.transactionDAO = new TransactionDAO(pool);
    }

    public List<Transaction> getTransactions(int accountId) {
        return transactionDAO.getTransactions(accountId);
    }

    public List<Transaction> getTransactionsByDate(int accountId, Timestamp from, Timestamp to) {
        return transactionDAO.getTransactionsByDate(accountId, from, to);
    }

    public void loginUnsafe(String email) {
        transactionDAO.loginUnsafe(email);
    }

    public void loginSafe(String email) {
        transactionDAO.loginSafe(email);
    }
}