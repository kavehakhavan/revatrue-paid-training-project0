
package com.revature.banking.repository;

import com.revature.banking.dto.AccountApplicationDTO;
import com.revature.banking.util.DatabaseConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDAO {

    private static final String COLUMNS =
            "application_id, user_id, account_type, " +
                    "status, application_date";

    // CREATE
    public int save(AccountApplicationDTO application) {

        String sql = "INSERT INTO account_applications " +
                "(user_id, account_type, status) " +
                "VALUES (?, ?, ?) RETURNING application_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, application.getUserId());
            statement.setString(2, application.getAccountType());
            statement.setString(3, application.getStatus());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("application_id");
                    application.setApplicationId(id);
                    return id;
                }
            }

            throw new SQLException("Application insert returned no ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Error saving application", e);
        }
    }

    // READ BY ID
    public AccountApplicationDTO findById(int applicationId) {

        String sql = "SELECT " + COLUMNS +
                " FROM account_applications WHERE application_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding application", e);
        }
    }

    // READ ALL
    public List<AccountApplicationDTO> findAll() {

        List<AccountApplicationDTO> applications = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM account_applications ORDER BY application_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                applications.add(mapResultSet(rs));
            }

            return applications;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving applications", e);
        }
    }

    // READ BY USER
    public List<AccountApplicationDTO> findByUserId(int userId) {

        List<AccountApplicationDTO> applications = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM account_applications WHERE user_id = ? " +
                "ORDER BY application_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSet(rs));
                }
            }

            return applications;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user applications", e);
        }
    }

    // READ PENDING
    public List<AccountApplicationDTO> findPending() {

        List<AccountApplicationDTO> applications = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM account_applications WHERE status = ? " +
                "ORDER BY application_date";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "PENDING");

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapResultSet(rs));
                }
            }

            return applications;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving pending applications", e);
        }
    }

    // UPDATE
    public boolean update(AccountApplicationDTO application) {

        String sql = "UPDATE account_applications SET " +
                "user_id = ?, account_type = ?, status = ? " +
                "WHERE application_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, application.getUserId());
            statement.setString(2, application.getAccountType());
            statement.setString(3, application.getStatus());
            statement.setInt(4, application.getApplicationId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating application", e);
        }
    }

    // DELETE
    public boolean deleteById(int applicationId) {

        String sql = "DELETE FROM account_applications " +
                "WHERE application_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting application", e);
        }
    }


    // READ APPLICATION AND LOCK IT FOR APPROVAL
    public AccountApplicationDTO findByIdForUpdate(
            Connection connection, int applicationId) throws SQLException {

        String sql = "SELECT application_id, user_id, account_type, " +
                "status, application_date " +
                "FROM account_applications " +
                "WHERE application_id = ? FOR UPDATE";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    AccountApplicationDTO application =
                            new AccountApplicationDTO();

                    application.setApplicationId(
                            rs.getInt("application_id"));
                    application.setUserId(rs.getInt("user_id"));
                    application.setAccountType(
                            rs.getString("account_type"));
                    application.setStatus(rs.getString("status"));
                    application.setApplicationDate(
                            rs.getTimestamp("application_date"));

                    return application;
                }
            }
        }

        return null;
    }

    // UPDATE APPLICATION STATUS WITH EXISTING CONNECTION
    public boolean updateStatus(
            Connection connection,
            int applicationId,
            String status) throws SQLException {

        String sql = "UPDATE account_applications " +
                "SET status = ? " +
                "WHERE application_id = ? AND status = 'PENDING'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, applicationId);

            return statement.executeUpdate() == 1;
        }
    }


    // RESULTSET MAPPER
    private AccountApplicationDTO mapResultSet(ResultSet rs)
            throws SQLException {

        AccountApplicationDTO application = new AccountApplicationDTO();

        application.setApplicationId(rs.getInt("application_id"));
        application.setUserId(rs.getInt("user_id"));
        application.setAccountType(rs.getString("account_type"));
        application.setStatus(rs.getString("status"));
        application.setApplicationDate(rs.getTimestamp("application_date"));

        return application;
    }
}
