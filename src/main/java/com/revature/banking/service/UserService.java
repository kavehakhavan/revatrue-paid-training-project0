
package com.revature.banking.service;

import com.revature.banking.dto.UserDTO;
import com.revature.banking.repository.UserDAO;

import java.util.List;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this(new UserDAO());
    }

    public UserService(UserDAO userDAO) {
        if (userDAO == null) {
            throw new IllegalArgumentException("UserDAO cannot be null");
        }
        this.userDAO = userDAO;
    }

    // REGISTER CUSTOMER
    public int register(UserDTO user) {

        validateUser(user);

        if (userDAO.findByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (userDAO.emailExists(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        // Public registration always creates a customer.
        user.setRole("CUSTOMER");

        return userDAO.save(user);
    }

    // LOGIN
    public UserDTO login(String username, String password) {

        if (isBlank(username) || isBlank(password)) {
            throw new IllegalArgumentException(
                    "Username and password are required"
            );
        }

        UserDTO user = userDAO.findByUsername(username);

        if (user == null || !password.equals(user.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid username or password"
            );
        }

        return user;
    }

    // READ USER BY ID
    public UserDTO getUserById(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return userDAO.findById(userId);
    }

    // READ ALL USERS
    public List<UserDTO> getAllUsers() {
        return userDAO.findAll();
    }

    // UPDATE USER
    public boolean updateUser(UserDTO user) {

        if (user == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user");
        }

        validateUser(user);

        UserDTO existingUser = userDAO.findById(user.getUserId());

        if (existingUser == null) {
            return false;
        }

        // Preserve the existing role.
        // Role changes must not come from customer input.
        user.setRole(existingUser.getRole());

        return userDAO.update(user);
    }

    // DELETE USER
    // Administrative operation only.
    public boolean deleteUser(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return userDAO.deleteById(userId);
    }

    // VALIDATE USER INFORMATION
    private void validateUser(UserDTO user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        if (isBlank(user.getUsername())) {
            throw new IllegalArgumentException("Username is required");
        }

        if (isBlank(user.getPassword())) {
            throw new IllegalArgumentException("Password is required");
        }

        if (isBlank(user.getFirstName())) {
            throw new IllegalArgumentException("First name is required");
        }

        if (isBlank(user.getLastName())) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (isBlank(user.getEmail())) {
            throw new IllegalArgumentException("Email is required");
        }

        if (!user.getEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
    }

    // HELPER METHOD
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
