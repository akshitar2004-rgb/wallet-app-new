package com.wallet;

import com.wallet.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class IsolationDemo {

    public static void main(String[] args) {
        // Two threads simulate two users accessing the same account
        Thread t1 = new Thread(IsolationDemo::transaction1);
        Thread t2 = new Thread(IsolationDemo::transaction2);

        t1.start();
        t2.start();
    }

    // Transaction 1: reads balance twice
    public static void transaction1() {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // control commit manually

            // Experiment isolation level here
            // Change this line to:
            // READ_COMMITTED → will see T2 update
            // REPEATABLE_READ → will NOT see T2 update
            conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);

            System.out.println("T1: Reading balance...");
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT balance FROM account WHERE id = 1");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("T1: Balance = " + rs.getDouble("balance"));
            }

            // Wait to allow T2 to update the balance
            Thread.sleep(5000);

            // Read again
            rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("T1: Balance after T2 update = " + rs.getDouble("balance"));
            }

            conn.commit(); // commit transaction
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Transaction 2: updates balance
    public static void transaction2() {
        try {
            Thread.sleep(2000); // Wait for T1 to read first

            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);

                // Isolation level for T2 is not very important here
                conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);

                System.out.println("T2: Updating balance...");
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE account SET balance = balance + 500 WHERE id = 1");
                ps.executeUpdate();

                conn.commit(); // commit update
                System.out.println("T2: Update committed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}