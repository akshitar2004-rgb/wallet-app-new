package com.wallet;

import com.wallet.pool.SimpleConnectionPool;
import com.wallet.service.AccountService;
import com.wallet.service.TransactionService;

import java.sql.Timestamp;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // ✅ CREATE CONNECTION POOL
        SimpleConnectionPool pool = null;

        try {
            pool = new SimpleConnectionPool(
                    "jdbc:postgresql://localhost:5432/walletdb",
                    "postgres",
                    "your_password",
                    5
            );
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // ✅ PASS POOL TO SERVICES
        AccountService accountService = new AccountService(pool);
        TransactionService transactionService = new TransactionService(pool);

        while (true) {

            System.out.println("\n--- WALLET MENU ---");
            System.out.println("1. Create Account");
            System.out.println("2. View Accounts");
            System.out.println("3. Transfer");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. View Transactions");
            System.out.println("7. View Transactions by Date");
            System.out.println("8. SQL Injection Demo (Unsafe)");
            System.out.println("9. SQL Injection Fix (Safe)");
            System.out.println("10. Exit");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    sc.nextLine();
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    System.out.print("Balance: ");
                    double bal = sc.nextDouble();
                    accountService.createAccount(name, email, bal);
                    break;

                case 2:
                    accountService.viewAccounts();
                    break;

                case 3:
                    System.out.print("From ID: ");
                    int from = sc.nextInt();
                    System.out.print("To ID: ");
                    int to = sc.nextInt();
                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();
                    accountService.transfer(from, to, amt);
                    break;

                case 4:
                    System.out.print("Account ID: ");
                    int accId1 = sc.nextInt();
                    System.out.print("Amount: ");
                    double depAmt = sc.nextDouble();
                    accountService.deposit(accId1, depAmt);
                    break;

                case 5:
                    System.out.print("Account ID: ");
                    int accId2 = sc.nextInt();
                    System.out.print("Amount: ");
                    double withAmt = sc.nextDouble();
                    accountService.withdraw(accId2, withAmt);
                    break;

                case 6:
                    System.out.print("Account ID: ");
                    int id = sc.nextInt();
                    transactionService.getTransactions(id)
                            .forEach(System.out::println);
                    break;

                case 7:
                    System.out.print("Account ID: ");
                    int accId = sc.nextInt();

                    System.out.print("From date (yyyy-mm-dd): ");
                    String fromDate = sc.next();

                    System.out.print("To date (yyyy-mm-dd): ");
                    String toDate = sc.next();

                    transactionService.getTransactionsByDate(
                            accId,
                            Timestamp.valueOf(fromDate + " 00:00:00"),
                            Timestamp.valueOf(toDate + " 23:59:59")
                    ).forEach(System.out::println);
                    break;

                case 8:
                    sc.nextLine();
                    System.out.print("Enter email: ");
                    String e1 = sc.nextLine();
                    transactionService.loginUnsafe(e1);
                    break;

                case 9:
                    sc.nextLine();
                    System.out.print("Enter email: ");
                    String e2 = sc.nextLine();
                    transactionService.loginSafe(e2);
                    break;

                case 10:
                    System.out.println("Exiting...");
                    System.exit(0);
            }
        }
    }
}