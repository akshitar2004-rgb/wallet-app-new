package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ExplainAnalyzeDemo {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {

            // Query without index
            System.out.println("=== Query Without Index ===");
            runExplain(conn, "SELECT * FROM account WHERE email='user5000@gmail.com'");

            // Query with index
            System.out.println("\n=== Query With Index ===");
            runExplain(conn, "EXPLAIN ANALYZE SELECT * FROM account WHERE email='user5000@gmail.com'");
        }
    }

    private static void runExplain(Connection conn, String sql) throws Exception {
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            // PostgreSQL returns a single column "QUERY PLAN" for EXPLAIN
            System.out.println(rs.getString(1));
        }
    }
}