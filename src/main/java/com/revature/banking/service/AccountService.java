
package com.revature.banking.service;

import com.revature.banking.dto.AccountDTO;
import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.repository.AccountDAO;
import com.revature.banking.repository.TransactionDAO;
import com.revature.banking.util.DatabaseConnectionFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    // CONSTRUCTORS
    public AccountService() {
        this(new AccountDAO(), new TransactionDAO());
    }

    public AccountService(AccountDAO accountDAO,
                          TransactionDAO transactionDAO) {

        if (accountDAO == null || transactionDAO == null) {
            throw new IllegalArgumentException("DAOs cannot be null");
        }

        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }

    // READ ACCOUNTS
    public AccountDTO getById(int accountId) {
        return accountDAO.findById(accountId);
    }

    public List<AccountDTO> getByUserId(int userId) {
        return accountDAO.findByUserId(userId);
    }

    public List<AccountDTO> getAll() {
        return accountDAO.findAll();
    }

    // DEPOSIT
    public boolean deposit(int userId, int accountId,
                           BigDecimal amount) {

        validateAmount(amount);

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection()) {

            connection.setAutoCommit(false);

            try {
                AccountDTO account =
                        accountDAO.findById(connection, accountId);

                validateAccount(account, userId);

                account.setBalance(
                        account.getBalance().add(amount));

                if (!accountDAO.update(connection, account)) {
                    throw new IllegalStateException(
                            "Account update failed");
                }

                TransactionDTO transaction = new TransactionDTO();
                transaction.setAccountId(accountId);
                transaction.setTransactionType("DEPOSIT");
                transaction.setAmount(amount);

                transactionDAO.save(connection, transaction);

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw new RuntimeException("Deposit failed", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error", e);
        }
    }

    // WITHDRAW
    public boolean withdraw(int userId, int accountId,
                            BigDecimal amount) {

        validateAmount(amount);

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection()) {

            connection.setAutoCommit(false);

            try {
                AccountDTO account =
                        accountDAO.findById(connection, accountId);

                validateAccount(account, userId);

                if (account.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient funds");
                }

                account.setBalance(
                        account.getBalance().subtract(amount));

                if (!accountDAO.update(connection, account)) {
                    throw new IllegalStateException(
                            "Account update failed");
                }

                TransactionDTO transaction = new TransactionDTO();
                transaction.setAccountId(accountId);
                transaction.setTransactionType("WITHDRAWAL");
                transaction.setAmount(amount);

                transactionDAO.save(connection, transaction);

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw new RuntimeException("Withdrawal failed", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error", e);
        }
    }

    // TRANSFER
    public boolean transfer(int userId,
                            int fromAccountId,
                            int toAccountId,
                            BigDecimal amount) {

        validateAmount(amount);

        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account");
        }

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection()) {

            connection.setAutoCommit(false);

            try {
                AccountDTO fromAccount =
                        accountDAO.findById(connection, fromAccountId);

                AccountDTO toAccount =
                        accountDAO.findById(connection, toAccountId);

                validateAccount(fromAccount, userId);
                validateActiveAccount(toAccount);

                if (fromAccount.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient funds");
                }

                // DEDUCT FROM SENDER
                fromAccount.setBalance(
                        fromAccount.getBalance().subtract(amount));

                // ADD TO RECEIVER
                toAccount.setBalance(
                        toAccount.getBalance().add(amount));

                // SAVE BOTH BALANCES
                if (!accountDAO.update(connection, fromAccount)) {
                    throw new IllegalStateException(
                            "Sender account update failed");
                }

                if (!accountDAO.update(connection, toAccount)) {
                    throw new IllegalStateException(
                            "Receiver account update failed");
                }

                // RECORD TRANSFER OUT
                TransactionDTO transferOut = new TransactionDTO();
                transferOut.setAccountId(fromAccountId);
                transferOut.setTransactionType("TRANSFER_OUT");
                transferOut.setAmount(amount);
                transferOut.setRelatedAccountId(toAccountId);

                transactionDAO.save(connection, transferOut);

                // RECORD TRANSFER IN
                TransactionDTO transferIn = new TransactionDTO();
                transferIn.setAccountId(toAccountId);
                transferIn.setTransactionType("TRANSFER_IN");
                transferIn.setAmount(amount);
                transferIn.setRelatedAccountId(fromAccountId);

                transactionDAO.save(connection, transferIn);

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw new RuntimeException("Transfer failed", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Database error", e);
        }
    }

    // VALIDATE CUSTOMER ACCOUNT
    private void validateAccount(AccountDTO account, int userId) {

        validateActiveAccount(account);

        if (userId <= 0 || account.getUserId() != userId) {
            throw new IllegalArgumentException(
                    "You do not own this account");
        }
    }

    // VALIDATE ACCOUNT STATUS
    private void validateActiveAccount(AccountDTO account) {

        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }

        if (!"ACTIVE".equals(account.getStatus())) {
            throw new IllegalArgumentException(
                    "Account is not active");
        }
    }

    // VALIDATE AMOUNT
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.signum() <= 0 ||
                amount.scale() > 2) {

            throw new IllegalArgumentException(
                    "Amount must be positive with at most two decimal places");
        }
    }
}
