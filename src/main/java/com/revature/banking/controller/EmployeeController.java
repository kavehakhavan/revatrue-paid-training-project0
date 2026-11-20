
package com.revature.banking.controller;

import com.revature.banking.dto.AccountApplicationDTO;
import com.revature.banking.dto.AccountDTO;
import com.revature.banking.dto.UserDTO;
import com.revature.banking.service.AccountService;
import com.revature.banking.service.ApplicationService;
import com.revature.banking.service.UserService;

import java.util.List;
import java.util.Scanner;

public class EmployeeController {

    private final Scanner scanner;
    private final UserService userService;
    private final ApplicationService applicationService;
    private final AccountService accountService;

    // CONSTRUCTOR
    public EmployeeController(Scanner scanner) {
        this.scanner = scanner;
        this.userService = new UserService();
        this.applicationService = new ApplicationService();
        this.accountService = new AccountService();
    }

    // EMPLOYEE DASHBOARD
    public void start(UserDTO employee) {

        if (employee == null ||
                !"EMPLOYEE".equals(employee.getRole())) {
            throw new IllegalArgumentException(
                    "Employee access required");
        }

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("         EMPLOYEE DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + employee.getFirstName());
            System.out.println("1. View All Customers");
            System.out.println("2. View Customer Details");
            System.out.println("3. View Pending Applications");
            System.out.println("4. Approve Application");
            System.out.println("5. Deny Application");
            System.out.println("6. View All Accounts");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1":
                        viewAllCustomers();
                        break;

                    case "2":
                        viewCustomerDetails();
                        break;

                    case "3":
                        viewPendingApplications();
                        break;

                    case "4":
                        approveApplication();
                        break;

                    case "5":
                        denyApplication();
                        break;

                    case "6":
                        viewAllAccounts();
                        break;

                    case "7":
                        System.out.println("Logging out...");
                        running = false;
                        break;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (RuntimeException e) {

                System.out.println(
                        "Operation failed: " + e.getMessage());
            }
        }
    }

    // VIEW ALL CUSTOMERS
    private void viewAllCustomers() {

        System.out.println("\n===== ALL CUSTOMERS =====");

        List<UserDTO> users = userService.getAllUsers();

        boolean found = false;

        for (UserDTO user : users) {

            if ("CUSTOMER".equals(user.getRole())) {

                found = true;

                System.out.println("--------------------------------");
                System.out.println("User ID: " + user.getUserId());
                System.out.println("Username: " + user.getUsername());
                System.out.println(
                        "Name: " + user.getFirstName() +
                                " " + user.getLastName());
                System.out.println("Email: " + user.getEmail());
            }
        }

        if (!found) {
            System.out.println("No customers found.");
        }
    }

    // VIEW CUSTOMER DETAILS
    private void viewCustomerDetails() {

        System.out.println("\n===== CUSTOMER DETAILS =====");

        int userId = readId("Enter Customer User ID: ");

        UserDTO customer = userService.getUserById(userId);

        if (customer == null ||
                !"CUSTOMER".equals(customer.getRole())) {

            System.out.println("Customer not found.");
            return;
        }

        System.out.println("\n--- PERSONAL INFORMATION ---");
        System.out.println("User ID: " + customer.getUserId());
        System.out.println("Username: " + customer.getUsername());
        System.out.println(
                "Name: " + customer.getFirstName() +
                        " " + customer.getLastName());
        System.out.println("Email: " + customer.getEmail());

        // Do not display customer passwords.

        System.out.println("\n--- ACCOUNTS ---");

        List<AccountDTO> accounts =
                accountService.getByUserId(userId);

        if (accounts.isEmpty()) {

            System.out.println("No accounts found.");

        } else {

            for (AccountDTO account : accounts) {

                System.out.println("--------------------------------");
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

        System.out.println("\n--- APPLICATIONS ---");

        List<AccountApplicationDTO> applications =
                applicationService.getByUserId(userId);

        if (applications.isEmpty()) {

            System.out.println("No applications found.");

        } else {

            for (AccountApplicationDTO application : applications) {

                System.out.println("--------------------------------");
                System.out.println(
                        "Application ID: " +
                                application.getApplicationId());
                System.out.println(
                        "Account Type: " +
                                application.getAccountType());
                System.out.println(
                        "Status: " + application.getStatus());
            }
        }
    }

    // VIEW PENDING APPLICATIONS
    private void viewPendingApplications() {

        System.out.println("\n===== PENDING APPLICATIONS =====");

        List<AccountApplicationDTO> applications =
                applicationService.getPending();

        if (applications.isEmpty()) {
            System.out.println("No pending applications.");
            return;
        }

        for (AccountApplicationDTO application : applications) {

            System.out.println("--------------------------------");
            System.out.println(
                    "Application ID: " +
                            application.getApplicationId());
            System.out.println(
                    "Customer User ID: " +
                            application.getUserId());
            System.out.println(
                    "Account Type: " +
                            application.getAccountType());
            System.out.println(
                    "Status: " + application.getStatus());
            System.out.println(
                    "Application Date: " +
                            application.getApplicationDate());
        }
    }

    // APPROVE APPLICATION
    private void approveApplication() {

        System.out.println("\n===== APPROVE APPLICATION =====");

        int applicationId =
                readId("Enter Application ID: ");

        int accountId =
                applicationService.approve(applicationId);

        System.out.println("\nApplication approved!");
        System.out.println("New Account ID: " + accountId);
    }

    // DENY APPLICATION
    private void denyApplication() {

        System.out.println("\n===== DENY APPLICATION =====");

        int applicationId =
                readId("Enter Application ID: ");

        boolean denied =
                applicationService.deny(applicationId);

        if (denied) {

            System.out.println("Application denied successfully.");

        } else {

            System.out.println("Application could not be denied.");
        }
    }

    // VIEW ALL ACCOUNTS
    private void viewAllAccounts() {

        System.out.println("\n===== ALL ACCOUNTS =====");

        List<AccountDTO> accounts = accountService.getAll();

        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (AccountDTO account : accounts) {

            System.out.println("--------------------------------");
            System.out.println(
                    "Account ID: " + account.getAccountId());
            System.out.println(
                    "Customer User ID: " + account.getUserId());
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

    // READ AND VALIDATE POSITIVE ID
    private int readId(String prompt) {

        System.out.print(prompt);

        String input = scanner.nextLine();

        try {

            int id = Integer.parseInt(input.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "ID must be a positive number.");
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please enter a valid numeric ID.");
        }
    }
}
