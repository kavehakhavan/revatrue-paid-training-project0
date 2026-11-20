
package com.revature.banking.repository;

import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.util.DatabaseConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private static final String COLUMNS =
            "transaction_id, account_id, transaction_type, " +
                    "amount, related_account_id, transaction_date";

    // CREATE
    public int save(TransactionDTO transaction) {

        try (Connection connection = DatabaseConnectionFactory.getConnection()) {
            return save(connection, transaction);

        } catch (SQLException e) {
            throw new RuntimeException("Error saving transaction", e);
        }
    }

    // CREATE USING EXISTING CONNECTION
    // Used for atomic banking operations.
    public int save(Connection connection, TransactionDTO transaction)
            throws SQLException {

        String sql = "INSERT INTO transactions " +
                "(account_id, transaction_type, amount, related_account_id) " +
                "VALUES (?, ?, ?, ?) RETURNING transaction_id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());

            if (transaction.getRelatedAccountId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, transaction.getRelatedAccountId());
            }

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("transaction_id");
                    transaction.setTransactionId(id);
                    return id;
                }
            }

            throw new SQLException("Transaction insert returned no ID.");
        }
    }

    // READ BY ID
    public TransactionDTO findById(int transactionId) {

        String sql = "SELECT " + COLUMNS +
                " FROM transactions WHERE transaction_id = ?";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transactionId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error finding transaction", e);
        }
    }

    // READ BY ACCOUNT
    public List<TransactionDTO> findByAccountId(int accountId) {

        List<TransactionDTO> transactions = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM transactions WHERE account_id = ? " +
                "ORDER BY transaction_date DESC, transaction_id DESC";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSet(rs));
                }
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving account transactions", e);
        }
    }

    // READ ALL
    public List<TransactionDTO> findAll() {

        List<TransactionDTO> transactions = new ArrayList<>();

        String sql = "SELECT " + COLUMNS +
                " FROM transactions " +
                "ORDER BY transaction_date DESC, transaction_id DESC";

        try (Connection connection = DatabaseConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapResultSet(rs));
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving transactions", e);
        }
    }

    // RESULTSET MAPPER
    private TransactionDTO mapResultSet(ResultSet rs)
            throws SQLException {

        TransactionDTO transaction = new TransactionDTO();

        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setAccountId(rs.getInt("account_id"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getBigDecimal("amount"));

        int relatedId = rs.getInt("related_account_id");

        if (rs.wasNull()) {
            transaction.setRelatedAccountId(null);
        } else {
            transaction.setRelatedAccountId(relatedId);
        }

        transaction.setTransactionDate(rs.getTimestamp("transaction_date"));

        return transaction;
    }
}
