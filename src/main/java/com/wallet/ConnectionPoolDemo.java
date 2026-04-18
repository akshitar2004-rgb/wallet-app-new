package com.wallet;

import com.wallet.pool.SimpleConnectionPool;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionPoolDemo {

    public static void main(String[] args) throws Exception {

        String url = "jdbc:postgresql://localhost:5432/wallet_db";
        String user = "postgres";
        String pass = "20221";

        // WITHOUT POOL
        long start1 = System.currentTimeMillis();

        for (int i = 0; i < 100; i++) {
            Connection conn = DriverManager.getConnection(url, user, pass);
            conn.close();
        }

        long end1 = System.currentTimeMillis();

        System.out.println("❌ Time WITHOUT pool: " + (end1 - start1) + " ms");


        // WITH POOL
        SimpleConnectionPool pool = new SimpleConnectionPool(url, user, pass, 5);

        long start2 = System.currentTimeMillis();

        for (int i = 0; i < 100; i++) {
            Connection conn = pool.getConnection();
            pool.releaseConnection(conn);
        }

        long end2 = System.currentTimeMillis();

        System.out.println("✅ Time WITH pool: " + (end2 - start2) + " ms");
    }
}