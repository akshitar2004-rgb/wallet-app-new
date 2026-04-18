package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.Statement;

public class CreateIndex {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE INDEX idx_account_email ON account(email)");
            System.out.println("Index created on account(email)");
        }
    }
}