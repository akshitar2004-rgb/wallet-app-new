package com.wallet;

import com.wallet.pool.SimpleConnectionPool;
import com.wallet.dao.TransactionDAO;

public class ConcurrencyDemo {

    public static void main(String[] args) throws Exception {

        SimpleConnectionPool pool = new SimpleConnectionPool(
                "jdbc:postgresql://localhost:5432/walletdb",
                "postgres",
                "20221",
                5
        );

        TransactionDAO dao = new TransactionDAO(pool);

        Thread t1 = new Thread(() -> {
            dao.withdrawWithoutLock(1, 300);
        }, "User-1");

        Thread t2 = new Thread(() -> {
            dao.withdrawWithoutLock(1, 500);
        }, "User-2");

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Done!");
    }
}