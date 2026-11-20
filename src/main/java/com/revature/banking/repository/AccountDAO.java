
package com.revature.banking.repository;

import com.revature.banking.dto.AccountDTO;
import com.revature.banking.util.DatabaseConnectionFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private static final String COLUMNS =
            "account_id, user_id, application_id, " +
                    "account_number, account_type, balance, status";

    // CREATE
    public int save(AccountDTO account) {

        String sql = "INSERT INTO accounts " +
                "(user_id, application_id, account_number, " +
                "account_type, balance, status) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING account_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, account.getUserId());
            statement.setInt(2, account.getApplicationId());
            statement.setString(3, account.getAccountNumber());
            statement.setString(4, account.getAccountType());
            statement.setBigDecimal(5, account.getBalance());
            statement.setString(6, account.getStatus());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("account_id");
                    account.setAccountId(id);
                    return id;
                }
            }

            throw new SQLException("Account insert returned no ID.");

        } catch (SQLException e) {
            throw new RuntimeException("Error saving account", e);
        }
    }


    // CREATE ACCOUNT USING EXISTING CONNECTION
    public int save(Connection connection, AccountDTO account)
            throws SQLException {

        String sql = "INSERT INTO accounts " +
                "(user_id, application_id, account_number, " +
                "account_type, balance, status) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING account_id";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, account.getUserId());
            statement.setInt(2, account.getApplicationId());
            statement.setString(3, account.getAccountNumber());
            statement.setString(4, account.getAccountType());
            statement.setBigDecimal(5, account.getBalance());
            statement.setString(6, account.getStatus());

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    int accountId = rs.getInt("account_id");
                    account.setAccountId(accountId);
                    return accountId;
                }
            }
        }

        throw new SQLException("Account insert returned no ID.");
    }


    // READ BY ID
    public AccountDTO findById(int accountId) {

        String sql = "SELECT " + COLUMNS +
                " FROM accounts WHERE account_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding account", e);
        }
    }

    // READ BY ACCOUNT NUMBER
    public AccountDTO findByAccountNumber(String accountNumber) {

        String sql = "SELECT " + COLUMNS +
                " FROM accounts WHERE account_number = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding account number", e);
        }
    }

    // READ BY USER
    public List<AccountDTO> findByUserId(int userId) {

        List<AccountDTO> accounts = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM accounts WHERE user_id = ? ORDER BY account_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapResultSet(rs));
                }
            }

            return accounts;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user accounts", e);
        }
    }

    // READ ALL
    public List<AccountDTO> findAll() {

        List<AccountDTO> accounts = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM accounts ORDER BY account_id";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                accounts.add(mapResultSet(rs));
            }

            return accounts;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving accounts", e);
        }
    }

    // UPDATE ACCOUNT DETAILS
    public boolean update(AccountDTO account) {

        String sql = "UPDATE accounts SET " +
                "account_number = ?, account_type = ?, " +
                "balance = ?, status = ? " +
                "WHERE account_id = ?";

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getAccountType());
            statement.setBigDecimal(3, account.getBalance());
            statement.setString(4, account.getStatus());
            statement.setInt(5, account.getAccountId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating account", e);
        }
    }



    // DELETE ACCOUNT
    public boolean deleteById(int accountId) {

        String sql = "DELETE FROM accounts WHERE account_id = ?";

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting account", e);
        }
    }



    // READ AND LOCK ACCOUNT FOR A TRANSACTION
    public AccountDTO findByIdForUpdate(
            Connection connection, int accountId)
            throws SQLException {

        String sql = "SELECT " + COLUMNS +
                " FROM accounts WHERE account_id = ? FOR UPDATE";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    // UPDATE ACCOUNT USING EXISTING CONNECTION
    public boolean update(
            Connection connection, AccountDTO account)
            throws SQLException {

        String sql = "UPDATE accounts SET " +
                "account_number = ?, account_type = ?, " +
                "balance = ?, status = ? " +
                "WHERE account_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getAccountType());
            statement.setBigDecimal(3, account.getBalance());
            statement.setString(4, account.getStatus());
            statement.setInt(5, account.getAccountId());

            return statement.executeUpdate() == 1;
        }
    }


    // READ ACCOUNT USING EXISTING CONNECTION
    public AccountDTO findById(Connection connection, int accountId)
            throws SQLException {

        String sql = "SELECT " + COLUMNS +
                " FROM accounts WHERE account_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }



    // RESULTSET MAPPER
    private AccountDTO mapResultSet(ResultSet rs)
            throws SQLException {

        AccountDTO account = new AccountDTO();

        account.setAccountId(rs.getInt("account_id"));
        account.setUserId(rs.getInt("user_id"));
        account.setApplicationId(rs.getInt("application_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setStatus(rs.getString("status"));

        return account;
    }

}
