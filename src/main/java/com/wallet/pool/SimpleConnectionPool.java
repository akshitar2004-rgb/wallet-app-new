package com.wallet.pool;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SimpleConnectionPool {

    private final List<Connection> pool;

    // Constructor → creates connections
    public SimpleConnectionPool(String url, String user, String pass, int size) throws SQLException {

        pool = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            Connection conn = DriverManager.getConnection(url, user, pass);
            pool.add(conn);
        }

        System.out.println("✅ Pool created with " + size + " connections");
    }

    // Get connection
    public synchronized Connection getConnection() {
        if (pool.isEmpty()) {
            throw new RuntimeException("❌ No connections available");
        }
        return pool.remove(pool.size() - 1);
    }

    // Return connection
    public synchronized void releaseConnection(Connection conn) {
        if (conn != null) {
            pool.add(conn);
        }
    }
}