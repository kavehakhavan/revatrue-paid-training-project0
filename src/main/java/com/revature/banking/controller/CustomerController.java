
package com.revature.banking.controller;

import com.revature.banking.dto.AccountApplicationDTO;
import com.revature.banking.dto.AccountDTO;
import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.dto.UserDTO;

import com.revature.banking.service.AccountService;
import com.revature.banking.service.ApplicationService;
import com.revature.banking.service.TransactionService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class CustomerController {

    private final Scanner scanner;
    private final ApplicationService applicationService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public CustomerController(Scanner scanner) {
        this.scanner = scanner;
        this.applicationService = new ApplicationService();
        this.accountService = new AccountService();
        this.transactionService = new TransactionService();
    }

    // CUSTOMER DASHBOARD
    public void start(UserDTO customer) {

        if (customer == null ||
                !"CUSTOMER".equals(customer.getRole())) {
            throw new IllegalArgumentException(
                    "Customer access required");
        }

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("         CUSTOMER DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + customer.getFirstName());
            System.out.println("1. Apply for an Account");
            System.out.println("2. View My Applications");
            System.out.println("3. View My Accounts");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer");
            System.out.println("7. View Transaction History");
            System.out.println("8. Logout");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        applyForAccount(customer);
                        break;

                    case "2":
                        viewApplications(customer);
                        break;

                    case "3":
                        viewAccounts(customer);
                        break;

                    case "4":
                        deposit(customer);
                        break;

                    case "5":
                        withdraw(customer);
                        break;

                    case "6":
                        transfer(customer);
                        break;

                    case "7":
                        viewTransactionHistory(customer);
                        break;

                    case "8":
                        System.out.println("Logging out...");
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());

            } catch (RuntimeException e) {
                System.out.println(
                        "Operation failed: " + e.getMessage());
            }
        }
    }

    // APPLY FOR ACCOUNT
    private void applyForAccount(UserDTO customer) {

        System.out.println("\n===== APPLY FOR ACCOUNT =====");
        System.out.println("1. Checking");
        System.out.println("2. Savings");
        System.out.print("Choose account type: ");

        String choice = scanner.nextLine().trim();
        String accountType;

        switch (choice) {
            case "1":
                accountType = "CHECKING";
                break;

            case "2":
                accountType = "SAVINGS";
                break;

            default:
                System.out.println("Invalid account type.");
                return;
        }

        int applicationId = applicationService.apply(
                customer.getUserId(), accountType);

        System.out.println("Application submitted successfully!");
        System.out.println("Application ID: " + applicationId);
        System.out.println("Status: PENDING");
    }

    // VIEW APPLICATIONS
    private void viewApplications(UserDTO customer) {

        System.out.println("\n===== MY APPLICATIONS =====");

        List<AccountApplicationDTO> applications =
                applicationService.getByUserId(
                        customer.getUserId());

        if (applications.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }

        for (AccountApplicationDTO application : applications) {

            System.out.println("----------------------------");
            System.out.println(
                    "Application ID: " +
                            application.getApplicationId());
            System.out.println(
                    "Account Type: " +
                            application.getAccountType());
            System.out.println(
                    "Status: " + application.getStatus());
            System.out.println(
                    "Date: " + application.getApplicationDate());
        }
    }

    // VIEW ACCOUNTS
    private void viewAccounts(UserDTO customer) {

        System.out.println("\n===== MY ACCOUNTS =====");

        List<AccountDTO> accounts =
                accountService.getByUserId(customer.getUserId());

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (AccountDTO account : accounts) {

            System.out.println("----------------------------");
            System.out.println(
                    "Account ID: " + account.getAccountId());
            System.out.println(
                    "Account Number: " + account.getAccountNumber());
            System.out.println(
                    "Account Type: " + account.getAccountType());
            System.out.println(
                    "Balance: $" + account.getBalance());
            System.out.println(
                    "Status: " + account.getStatus());
        }
    }

    // DEPOSIT
    private void deposit(UserDTO customer) {

        System.out.println("\n===== DEPOSIT =====");

        int accountId = readId("Enter Account ID: ");
        BigDecimal amount = readAmount("Enter Amount: ");

        accountService.deposit(
                customer.getUserId(), accountId, amount);

        System.out.println("Deposit successful!");
    }

    // WITHDRAW
    private void withdraw(UserDTO customer) {

        System.out.println("\n===== WITHDRAW =====");

        int accountId = readId("Enter Account ID: ");
        BigDecimal amount = readAmount("Enter Amount: ");

        accountService.withdraw(
                customer.getUserId(), accountId, amount);

        System.out.println("Withdrawal successful!");
    }

    // TRANSFER
    private void transfer(UserDTO customer) {

        System.out.println("\n===== TRANSFER =====");

        int fromAccountId =
                readId("Enter Your Account ID: ");

        int toAccountId =
                readId("Enter Destination Account ID: ");

        BigDecimal amount =
                readAmount("Enter Amount: ");

        accountService.transfer(
                customer.getUserId(),
                fromAccountId,
                toAccountId,
                amount);

        System.out.println("Transfer successful!");
    }

    // VIEW TRANSACTION HISTORY
    private void viewTransactionHistory(UserDTO customer) {

        System.out.println("\n===== TRANSACTION HISTORY =====");

        int accountId = readId("Enter Account ID: ");

        // Verify account ownership before showing history.
        AccountDTO account = accountService.getById(accountId);

        if (account == null ||
                account.getUserId() != customer.getUserId()) {
            throw new IllegalArgumentException(
                    "Account not found or access denied");
        }

        List<TransactionDTO> transactions =
                transactionService.getByAccountId(accountId);

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (TransactionDTO transaction : transactions) {

            System.out.println("----------------------------");
            System.out.println(
                    "Transaction ID: " +
                            transaction.getTransactionId());
            System.out.println(
                    "Type: " + transaction.getTransactionType());
            System.out.println(
                    "Amount: $" + transaction.getAmount());
            System.out.println(
                    "Related Account: " +
                            transaction.getRelatedAccountId());
            System.out.println(
                    "Date: " + transaction.getTransactionDate());
        }
    }

    // READ POSITIVE INTEGER ID
    private int readId(String prompt) {

        System.out.print(prompt);

        try {
            int id = Integer.parseInt(
                    scanner.nextLine().trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "ID must be positive");
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid numeric ID");
        }
    }

    // READ POSITIVE MONEY AMOUNT
    private BigDecimal readAmount(String prompt) {

        System.out.print(prompt);

        try {
            BigDecimal amount = new BigDecimal(
                    scanner.nextLine().trim());

            if (amount.signum() <= 0 || amount.scale() > 2) {
                throw new IllegalArgumentException(
                        "Amount must be positive with at most two decimal places");
            }

            return amount;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid amount");
        }
    }
}
