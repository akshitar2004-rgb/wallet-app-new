package com.wallet.dao;

import com.wallet.model.Transaction;
import com.wallet.pool.SimpleConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private final SimpleConnectionPool pool;

    public TransactionDAO(SimpleConnectionPool pool) {
        this.pool = pool;
    }

    // ================= CREATE ACCOUNT =================
    public void createAccount(String name, String email, double balance) {
        Connection conn = pool.getConnection();

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO accounts(name,email,balance) VALUES (?,?,?)");

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setDouble(3, balance);
            ps.executeUpdate();

            System.out.println("✅ Account created!");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ================= VIEW ACCOUNTS =================
    public void viewAccounts() {
        Connection conn = pool.getConnection();

        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM accounts");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                                rs.getString("name") + " | " +
                                rs.getDouble("balance") + " | " +
                                rs.getString("email")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ================= DEPOSIT =================
    public void deposit(int accountId, double amount) {
        Connection conn = pool.getConnection();

        try {
            conn.setAutoCommit(false);

            PreparedStatement update = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE id=?");
            update.setDouble(1, amount);
            update.setInt(2, accountId);
            update.executeUpdate();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO transactions(from_account_id,to_account_id,type,amount) VALUES (?,?,?,?)");

            ps.setNull(1, Types.INTEGER);
            ps.setInt(2, accountId);
            ps.setString(3, "DEPOSIT");
            ps.setDouble(4, amount);
            ps.executeUpdate();

            conn.commit();
            System.out.println("✅ Deposit Successful");

        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (Exception e) {}
            pool.releaseConnection(conn);
        }
    }

    // ================= WITHDRAW =================
    public void withdraw(int accountId, double amount) {
        Connection conn = pool.getConnection();

        try {
            conn.setAutoCommit(false);

            PreparedStatement check = conn.prepareStatement(
                    "SELECT balance FROM accounts WHERE id=?");
            check.setInt(1, accountId);
            ResultSet rs = check.executeQuery();

            if (rs.next() && rs.getDouble("balance") < amount) {
                System.out.println("❌ Insufficient balance");
                conn.rollback();
                return;
            }

            PreparedStatement update = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE id=?");
            update.setDouble(1, amount);
            update.setInt(2, accountId);
            update.executeUpdate();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO transactions(from_account_id,to_account_id,type,amount) VALUES (?,?,?,?)");

            ps.setInt(1, accountId);
            ps.setNull(2, Types.INTEGER);
            ps.setString(3, "WITHDRAW");
            ps.setDouble(4, amount);
            ps.executeUpdate();

            conn.commit();
            System.out.println("✅ Withdraw Successful");

        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (Exception e) {}
            pool.releaseConnection(conn);
        }
    }

    // ================= TRANSFER =================
    public void transfer(int fromId, int toId, double amount) {

        Connection conn = pool.getConnection();

        try {
            conn.setAutoCommit(false);

            PreparedStatement check = conn.prepareStatement(
                    "SELECT balance FROM accounts WHERE id=?");
            check.setInt(1, fromId);
            ResultSet rs = check.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("Sender not found");
            }

            if (rs.getDouble("balance") < amount) {
                System.out.println("❌ Insufficient balance");
                conn.rollback();
                return;
            }

            PreparedStatement deduct = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE id=?");
            deduct.setDouble(1, amount);
            deduct.setInt(2, fromId);
            deduct.executeUpdate();

            PreparedStatement add = conn.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE id=?");
            add.setDouble(1, amount);
            add.setInt(2, toId);
            int updated = add.executeUpdate();

            if (updated == 0) {
                throw new RuntimeException("Receiver not found");
            }

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO transactions(from_account_id,to_account_id,type,amount) VALUES (?,?,?,?)");

            ps.setInt(1, fromId);
            ps.setInt(2, toId);
            ps.setString(3, "TRANSFER");
            ps.setDouble(4, amount);
            ps.executeUpdate();

            conn.commit();
            System.out.println("✅ Transfer Successful");

        } catch (Exception e) {
            try {
                conn.rollback();
                System.out.println("❌ Transfer failed. Rolled back.");
            } catch (Exception ex) {}
            e.printStackTrace();

        } finally {
            try { conn.setAutoCommit(true); } catch (Exception e) {}
            pool.releaseConnection(conn);
        }
    }

    // ================= CONCURRENCY TEST =================
    public void withdrawWithoutLock(int accountId, double amount) {

        Connection conn = pool.getConnection();

        try {
            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT balance FROM accounts WHERE id=?");
            ps1.setInt(1, accountId);
            ResultSet rs = ps1.executeQuery();

            double balance = 0;
            if (rs.next()) {
                balance = rs.getDouble("balance");
            }

            System.out.println(Thread.currentThread().getName() +
                    " read balance: " + balance);

            Thread.sleep(3000);

            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE accounts SET balance=? WHERE id=?");
            ps2.setDouble(1, balance - amount);
            ps2.setInt(2, accountId);
            ps2.executeUpdate();

            conn.commit();

            System.out.println(Thread.currentThread().getName() +
                    " withdrew: " + amount);

        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (Exception e) {}
            pool.releaseConnection(conn);
        }
    }

    // ================= VIEW TRANSACTIONS =================
    public List<Transaction> getTransactions(int id) {

        List<Transaction> list = new ArrayList<>();
        Connection conn = pool.getConnection();

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM transactions WHERE from_account_id=? OR to_account_id=?");

            ps.setInt(1, id);
            ps.setInt(2, id);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("from_account_id"),
                        rs.getInt("to_account_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }

        return list;
    }

    // ================= VIEW BY DATE =================
    public List<Transaction> getTransactionsByDate(int id, Timestamp from, Timestamp to) {

        List<Transaction> list = new ArrayList<>();
        Connection conn = pool.getConnection();

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM transactions WHERE (from_account_id=? OR to_account_id=?) AND created_at BETWEEN ? AND ?");

            ps.setInt(1, id);
            ps.setInt(2, id);
            ps.setTimestamp(3, from);
            ps.setTimestamp(4, to);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("from_account_id"),
                        rs.getInt("to_account_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }

        return list;
    }

    // ================= SQL INJECTION =================
    public void loginUnsafe(String email) {

        Connection conn = pool.getConnection();

        try {
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM accounts WHERE email = '" + email + "'";
            System.out.println("Executing Query: " + query);

            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                System.out.println("Logged in as: " + rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    // ================= SAFE LOGIN =================
    public void loginSafe(String email) {

        Connection conn = pool.getConnection();

        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM accounts WHERE email = ?");

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("Logged in as: " + rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }
    }
}