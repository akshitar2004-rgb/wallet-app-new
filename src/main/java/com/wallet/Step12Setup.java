package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public class Step12Setup {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Drop old table
            stmt.execute("DROP TABLE IF EXISTS account");

            // Create table
            stmt.execute("CREATE TABLE account (" +
                    "id SERIAL PRIMARY KEY," +
                    "email VARCHAR(100) UNIQUE NOT NULL," +
                    "balance NUMERIC(12,2) NOT NULL" +
                    ")");

            // Insert 10,000 accounts
            for (int i = 1; i <= 10000; i++) {
                String sql = String.format(
                        "INSERT INTO account (email, balance) VALUES ('user%d@gmail.com', %d)", i, 1000 + i * 10);
                stmt.addBatch(sql);
            }
            stmt.executeBatch();

            System.out.println("Step 12 setup complete: table created and 10,000 accounts inserted.");
        }
    }
}