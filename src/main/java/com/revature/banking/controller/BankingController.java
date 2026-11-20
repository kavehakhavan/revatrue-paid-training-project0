package com.revature.banking.controller;

import com.revature.banking.dto.UserDTO;
import com.revature.banking.service.UserService;

import java.util.Scanner;

public class BankingController {

    private final Scanner scanner;
    private final UserService userService;

    // DEFAULT CONSTRUCTOR
    public BankingController() {
        this.scanner = new Scanner(System.in);
        this.userService = new UserService();
    }

    // START APPLICATION
    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("================================");
            System.out.println("*    WELCOME TO REVATURE BANK  *");
            System.out.println("================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    register();
                    break;

                case "2":
                    login();
                    break;

                case "3":
                    System.out.println(
                            "Thank you for using Revature Bank!");
                    running = false;
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Please try again.");
            }
        }
    }

    // CUSTOMER REGISTRATION
    private void register() {

        System.out.println("\n===== CUSTOMER REGISTRATION =====");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        UserDTO user = new UserDTO();

        user.setUsername(username);
        user.setPassword(password);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);

        try {

            int userId = userService.register(user);

            System.out.println("\nRegistration successful!");
            System.out.println("Your User ID: " + userId);
            System.out.println(
                    "You can now log in using your credentials.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Registration failed: " + e.getMessage());

        } catch (RuntimeException e) {

            System.out.println(
                    "Registration failed due to a database error.");
        }
    }

    // USER LOGIN
    private void login() {

        System.out.println("\n===== USER LOGIN =====");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {

            UserDTO user = userService.login(username, password);

            if (user == null) {
                System.out.println(
                        "Login failed: Invalid username or password.");
                return;
            }

            System.out.println("\nLogin successful!");
            System.out.println(
                    "Welcome, " + user.getFirstName() + "!");

            // REDIRECT CUSTOMER TO CUSTOMER DASHBOARD
            if ("CUSTOMER".equals(user.getRole())) {

                CustomerController customerController =
                        new CustomerController(scanner);

                customerController.start(user);

                // REDIRECT EMPLOYEE TO EMPLOYEE DASHBOARD
            } else if ("EMPLOYEE".equals(user.getRole())) {

                EmployeeController employeeController =
                        new EmployeeController(scanner);

                employeeController.start(user);

            } else {

                System.out.println(
                        "Access denied: Unknown user role.");
            }

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Login failed: " + e.getMessage());

        } catch (RuntimeException e) {

            System.out.println(
                    "An error occurred: " + e.getMessage());
        }
    }
}
