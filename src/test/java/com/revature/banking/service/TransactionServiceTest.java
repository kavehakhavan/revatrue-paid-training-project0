
package com.revature.banking.service;

import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.repository.TransactionDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {

    private TransactionDAO transactionDAO;
    private TransactionService transactionService;
    private TransactionDTO transaction;

    @BeforeEach
    void setUp() {

        transactionDAO = mock(TransactionDAO.class);
        transactionService = new TransactionService(transactionDAO);

        transaction = new TransactionDTO();
        transaction.setTransactionId(1);
        transaction.setAccountId(10);
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(new BigDecimal("100.00"));
    }

    // CONSTRUCTOR TEST

    @Test
    void constructorRejectsNullDAO() {

        assertThrows(IllegalArgumentException.class,
                () -> new TransactionService(null));
    }

    // GET TRANSACTION BY ID

    @Test
    void getByIdSuccess() {

        when(transactionDAO.findById(1))
                .thenReturn(transaction);

        TransactionDTO result = transactionService.getById(1);

        assertSame(transaction, result);
        verify(transactionDAO).findById(1);
    }

    @Test
    void getByIdNotFound() {

        when(transactionDAO.findById(99))
                .thenReturn(null);

        assertNull(transactionService.getById(99));
    }

    @Test
    void getByIdInvalid() {

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getById(0));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getById(-1));

        verifyNoInteractions(transactionDAO);
    }

    // GET TRANSACTIONS BY ACCOUNT

    @Test
    void getByAccountIdSuccess() {

        List<TransactionDTO> transactions =
                Arrays.asList(transaction);

        when(transactionDAO.findByAccountId(10))
                .thenReturn(transactions);

        List<TransactionDTO> result =
                transactionService.getByAccountId(10);

        assertEquals(1, result.size());
        assertEquals("DEPOSIT",
                result.get(0).getTransactionType());

        verify(transactionDAO).findByAccountId(10);
    }

    @Test
    void getByAccountIdEmpty() {

        when(transactionDAO.findByAccountId(10))
                .thenReturn(Collections.emptyList());

        assertTrue(transactionService
                .getByAccountId(10).isEmpty());
    }

    @Test
    void getByAccountIdInvalid() {

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getByAccountId(0));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getByAccountId(-5));

        verifyNoInteractions(transactionDAO);
    }

    // GET ALL TRANSACTIONS

    @Test
    void getAllSuccess() {

        when(transactionDAO.findAll())
                .thenReturn(Arrays.asList(transaction));

        List<TransactionDTO> result =
                transactionService.getAll();

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getTransactionId());

        verify(transactionDAO).findAll();
    }

    @Test
    void getAllEmpty() {

        when(transactionDAO.findAll())
                .thenReturn(Collections.emptyList());

        assertTrue(transactionService.getAll().isEmpty());
    }
}
