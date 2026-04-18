package com.wallet.config;

import java.sql.Connection;
import java.sql.Statement;

public class SchemaInitializer {

    public static void initialize() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            String accountsTable = "CREATE TABLE IF NOT EXISTS accounts (" +
                    "id SERIAL PRIMARY KEY," +
                    "name VARCHAR(100)," +
                    "balance DOUBLE PRECISION," +
                    "email VARCHAR(100)," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";

            String transactionsTable = "CREATE TABLE IF NOT EXISTS transactions (" +
                    "id SERIAL PRIMARY KEY," +
                    "from_account_id INT," +
                    "to_account_id INT," +
                    "type VARCHAR(50)," +
                    "amount DOUBLE PRECISION," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "CONSTRAINT fk_from_account FOREIGN KEY (from_account_id) REFERENCES accounts(id) ON DELETE CASCADE," +
                    "CONSTRAINT fk_to_account FOREIGN KEY (to_account_id) REFERENCES accounts(id) ON DELETE CASCADE" +
                    ")";

            stmt.execute(accountsTable);
            stmt.execute(transactionsTable);

            System.out.println("✅ Tables created successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        initialize();
    }
}