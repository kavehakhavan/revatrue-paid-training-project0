package com.revature.banking;
import com.revature.banking.controller.BankingController;
import com.revature.banking.util.*;

import java.sql.Connection;
import java.sql.SQLException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.



public class Main {

    public static void main(String[] args) {

        BankingController controller = new BankingController();
        controller.start();

// Test connection
//        try (Connection connection =
//                     DatabaseConnectionFactory.getConnection()) {
//
//            System.out.println("Connected to AWS RDS successfully!");
//            System.out.println("Database: " + connection.getCatalog());
//
//        } catch (SQLException | IllegalStateException e) {
//            System.out.println("Connection failed: " + e.getMessage());
//        }


    }
}
