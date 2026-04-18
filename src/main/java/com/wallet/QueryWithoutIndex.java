package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class QueryWithoutIndex {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            long start = System.currentTimeMillis();

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM account WHERE email='user5000@gmail.com'");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Found: " + rs.getString("email"));
            }

            long end = System.currentTimeMillis();
            System.out.println("Query time without index: " + (end - start) + " ms");
        }
    }
}