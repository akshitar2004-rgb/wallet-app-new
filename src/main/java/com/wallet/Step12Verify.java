package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Step12Verify {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) AS total FROM account");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Total accounts: " + rs.getInt("total"));
            }
        }
    }
}