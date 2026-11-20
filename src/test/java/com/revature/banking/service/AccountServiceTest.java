
package com.revature.banking.service;

import com.revature.banking.dto.AccountDTO;
import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.repository.AccountDAO;
import com.revature.banking.repository.TransactionDAO;
import com.revature.banking.util.DatabaseConnectionFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AccountServiceTest {

    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private AccountService accountService;
    private Connection connection;

    private AccountDTO account;

    @BeforeEach
    void setUp() {

        accountDAO = mock(AccountDAO.class);
        transactionDAO = mock(TransactionDAO.class);
        connection = mock(Connection.class);

        accountService = new AccountService(
                accountDAO, transactionDAO);

        account = createAccount(10, 1, "500.00");
    }

    private AccountDTO createAccount(
            int accountId, int userId, String balance) {

        AccountDTO result = new AccountDTO();

        result.setAccountId(accountId);
        result.setUserId(userId);
        result.setAccountType("CHECKING");
        result.setStatus("ACTIVE");
        result.setBalance(new BigDecimal(balance));

        return result;
    }

    // CONSTRUCTOR AND READ TESTS

    @Test
    void constructorRejectsNullDAO() {

        assertThrows(IllegalArgumentException.class,
                () -> new AccountService(null, transactionDAO));

        assertThrows(IllegalArgumentException.class,
                () -> new AccountService(accountDAO, null));
    }

    @Test
    void getByIdSuccess() {

        when(accountDAO.findById(10)).thenReturn(account);

        assertSame(account, accountService.getById(10));
    }

    @Test
    void getByUserIdSuccess() {

        when(accountDAO.findByUserId(1))
                .thenReturn(Arrays.asList(account));

        assertEquals(1, accountService.getByUserId(1).size());
    }

    @Test
    void getAllSuccess() {

        when(accountDAO.findAll())
                .thenReturn(Arrays.asList(account));

        assertEquals(1, accountService.getAll().size());
    }

    // DEPOSIT TESTS

    @Test
    void depositSuccess() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(true);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertTrue(accountService.deposit(
                    1, 10, new BigDecimal("100.00")));

            assertEquals(new BigDecimal("600.00"),
                    account.getBalance());

            ArgumentCaptor<TransactionDTO> captor =
                    ArgumentCaptor.forClass(TransactionDTO.class);

            verify(transactionDAO).save(
                    eq(connection), captor.capture());

            assertEquals("DEPOSIT",
                    captor.getValue().getTransactionType());

            assertEquals(new BigDecimal("100.00"),
                    captor.getValue().getAmount());

            verify(connection).commit();
            verify(connection, never()).rollback();
        }
    }

    @Test
    void depositRejectsInvalidAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(
                        1, 10, BigDecimal.ZERO));

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(
                        1, 10, new BigDecimal("-10.00")));

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(
                        1, 10, new BigDecimal("10.999")));

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(1, 10, null));
    }

    @Test
    void depositRejectsWrongOwner() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            2, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    @Test
    void depositRejectsInactiveAccount() throws SQLException {

        account.setStatus("CLOSED");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            1, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
        }
    }

    @Test
    void depositRejectsMissingAccount() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(null);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            1, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
        }
    }

    @Test
    void depositRollsBackWhenUpdateFails() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(false);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            1, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
            verifyNoInteractions(transactionDAO);
        }
    }

    @Test
    void depositRollsBackWhenTransactionSaveFails()
            throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(true);

        when(transactionDAO.save(
                eq(connection), any(TransactionDTO.class)))
                .thenThrow(new SQLException("Insert failed"));

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            1, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    // WITHDRAWAL TESTS

    @Test
    void withdrawSuccess() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(true);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertTrue(accountService.withdraw(
                    1, 10, new BigDecimal("100.00")));

            assertEquals(new BigDecimal("400.00"),
                    account.getBalance());

            ArgumentCaptor<TransactionDTO> captor =
                    ArgumentCaptor.forClass(TransactionDTO.class);

            verify(transactionDAO).save(
                    eq(connection), captor.capture());

            assertEquals("WITHDRAWAL",
                    captor.getValue().getTransactionType());

            verify(connection).commit();
        }
    }

    @Test
    void withdrawInsufficientFunds() throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.withdraw(
                            1, 10, new BigDecimal("600.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    @Test
    void withdrawRejectsInvalidAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(1, 10, null));

        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(
                        1, 10, BigDecimal.ZERO));
    }

    @Test
    void withdrawRollsBackWhenUpdateFails()
            throws SQLException {

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(false);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.withdraw(
                            1, 10, new BigDecimal("50.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    // TRANSFER TESTS

    @Test
    void transferSuccess() throws SQLException {

        AccountDTO receiver =
                createAccount(20, 2, "200.00");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.findById(connection, 20))
                .thenReturn(receiver);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(true);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertTrue(accountService.transfer(
                    1, 10, 20, new BigDecimal("100.00")));

            assertEquals(new BigDecimal("400.00"),
                    account.getBalance());

            assertEquals(new BigDecimal("300.00"),
                    receiver.getBalance());

            ArgumentCaptor<TransactionDTO> captor =
                    ArgumentCaptor.forClass(TransactionDTO.class);

            verify(transactionDAO, times(2)).save(
                    eq(connection), captor.capture());

            assertEquals("TRANSFER_OUT",
                    captor.getAllValues().get(0)
                            .getTransactionType());

            assertEquals("TRANSFER_IN",
                    captor.getAllValues().get(1)
                            .getTransactionType());

            assertEquals(Integer.valueOf(20),
                    captor.getAllValues().get(0)
                            .getRelatedAccountId());

            assertEquals(Integer.valueOf(10),
                    captor.getAllValues().get(1)
                            .getRelatedAccountId());

            verify(connection).commit();
        }
    }

    @Test
    void transferRejectsSameAccount() {

        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(
                        1, 10, 10, new BigDecimal("50.00")));
    }

    @Test
    void transferRejectsInvalidAmount() {

        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(
                        1, 10, 20, BigDecimal.ZERO));
    }

    @Test
    void transferInsufficientFunds() throws SQLException {

        AccountDTO receiver =
                createAccount(20, 2, "200.00");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.findById(connection, 20))
                .thenReturn(receiver);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.transfer(
                            1, 10, 20, new BigDecimal("600.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
        }
    }

    @Test
    void transferRejectsWrongOwner() throws SQLException {

        AccountDTO receiver =
                createAccount(20, 2, "200.00");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.findById(connection, 20))
                .thenReturn(receiver);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.transfer(
                            2, 10, 20, new BigDecimal("50.00")));

            verify(connection).rollback();
        }
    }

    @Test
    void transferRejectsInactiveReceiver() throws SQLException {

        AccountDTO receiver =
                createAccount(20, 2, "200.00");

        receiver.setStatus("CLOSED");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.findById(connection, 20))
                .thenReturn(receiver);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.transfer(
                            1, 10, 20, new BigDecimal("50.00")));

            verify(connection).rollback();
        }
    }

    @Test
    void transferRollsBackWhenReceiverUpdateFails()
            throws SQLException {

        AccountDTO receiver =
                createAccount(20, 2, "200.00");

        when(accountDAO.findById(connection, 10))
                .thenReturn(account);

        when(accountDAO.findById(connection, 20))
                .thenReturn(receiver);

        when(accountDAO.update(eq(connection), any(AccountDTO.class)))
                .thenReturn(true, false);

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenReturn(connection);

            assertThrows(RuntimeException.class,
                    () -> accountService.transfer(
                            1, 10, 20, new BigDecimal("50.00")));

            verify(connection).rollback();
            verify(connection, never()).commit();
            verifyNoInteractions(transactionDAO);
        }
    }

    // DATABASE ERROR TEST

    @Test
    void depositConnectionFailure() {

        try (MockedStatic<DatabaseConnectionFactory> mocked =
                     mockStatic(DatabaseConnectionFactory.class)) {

            mocked.when(DatabaseConnectionFactory::getConnection)
                    .thenThrow(new SQLException("Connection failed"));

            assertThrows(RuntimeException.class,
                    () -> accountService.deposit(
                            1, 10, new BigDecimal("50.00")));
        }
    }
}
