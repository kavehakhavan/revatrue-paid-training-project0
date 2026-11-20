
package com.revature.banking.repository;

import com.revature.banking.dto.UserDTO;
import com.revature.banking.util.DatabaseConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private static final String USER_COLUMNS =
            "user_id, username, password, first_name, " +
                    "last_name, email, role";


    // CREATE
    public int save(UserDTO user) {

        String sql = "INSERT INTO users " +
                "(username, password, first_name, last_name, email, role) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING user_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getFirstName());
            statement.setString(4, user.getLastName());
            statement.setString(5, user.getEmail());
            statement.setString(6, user.getRole());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    int generatedId = resultSet.getInt("user_id");
                    user.setUserId(generatedId);
                    return generatedId;
                }
            }

            throw new SQLException("User insert returned no ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Error saving user", e);
        }
    }


    // CHECK EXISTING EMAIL
    public boolean emailExists(String email) {

        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error checking existing email", e);
        }
    }


    // READ BY ID
    public UserDTO findById(int userId) {

        String sql = "SELECT " + USER_COLUMNS +
                " FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by ID", e);
        }

        return null;
    }


    // READ BY USERNAME
    public UserDTO findByUsername(String username) {

        String sql = "SELECT " + USER_COLUMNS +
                " FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by username", e);
        }

        return null;
    }


    // READ ALL
    public List<UserDTO> findAll() {

        List<UserDTO> users = new ArrayList<>();

        String sql = "SELECT " + USER_COLUMNS +
                " FROM users ORDER BY user_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapResultSetToUser(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving users", e);
        }

        return users;
    }


    // UPDATE
    public boolean update(UserDTO user) {

        String sql = "UPDATE users SET " +
                "username = ?, password = ?, first_name = ?, " +
                "last_name = ?, email = ?, role = ? " +
                "WHERE user_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getFirstName());
            statement.setString(4, user.getLastName());
            statement.setString(5, user.getEmail());
            statement.setString(6, user.getRole());
            statement.setInt(7, user.getUserId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user", e);
        }
    }


    // DELETE
    public boolean deleteById(int userId) {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user", e);
        }
    }


    // HELPER METHOD: RESULTSET TO USER DTO
    private UserDTO mapResultSetToUser(ResultSet resultSet)
            throws SQLException {

        UserDTO user = new UserDTO();

        user.setUserId(resultSet.getInt("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setPassword(resultSet.getString("password"));
        user.setFirstName(resultSet.getString("first_name"));
        user.setLastName(resultSet.getString("last_name"));
        user.setEmail(resultSet.getString("email"));
        user.setRole(resultSet.getString("role"));

        return user;
    }
}
