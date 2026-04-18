package com.wallet.dao;

import com.wallet.model.Account;
import com.wallet.pool.SimpleConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private final SimpleConnectionPool pool;

    public AccountDAO(SimpleConnectionPool pool) {
        this.pool = pool;
    }

    public void createAccount(String name, double balance, String email) {

        Connection conn = pool.getConnection();

        try {
            String query = "INSERT INTO accounts (name, balance, email) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            ps.setDouble(2, balance);
            ps.setString(3, email);

            ps.executeUpdate();

            System.out.println("✅ Account created!");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }
    }

    public List<Account> getAllAccounts() {

        List<Account> list = new ArrayList<>();
        Connection conn = pool.getConnection();

        try {
            String query = "SELECT * FROM accounts";

            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Account(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("balance"),
                        rs.getString("email")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }

        return list;
    }

    public Account getAccountById(int id) {

        Connection conn = pool.getConnection();

        try {
            String query = "SELECT * FROM accounts WHERE id = ?";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Account(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("balance"),
                        rs.getString("email")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.releaseConnection(conn);
        }

        return null;
    }
}