
package com.revature.banking.service;

import com.revature.banking.dto.TransactionDTO;
import com.revature.banking.repository.TransactionDAO;

import java.util.List;

public class TransactionService {

    private final TransactionDAO transactionDAO;

    // DEFAULT CONSTRUCTOR
    public TransactionService() {
        this(new TransactionDAO());
    }

    // CONSTRUCTOR FOR TESTING
    public TransactionService(TransactionDAO transactionDAO) {

        if (transactionDAO == null) {
            throw new IllegalArgumentException(
                    "TransactionDAO cannot be null");
        }

        this.transactionDAO = transactionDAO;
    }

    // READ TRANSACTION BY ID
    public TransactionDTO getById(int transactionId) {

        validateId(transactionId);

        return transactionDAO.findById(transactionId);
    }

    // READ TRANSACTIONS BY ACCOUNT
    public List<TransactionDTO> getByAccountId(int accountId) {

        validateId(accountId);

        return transactionDAO.findByAccountId(accountId);
    }

    // READ ALL TRANSACTIONS
    public List<TransactionDTO> getAll() {

        return transactionDAO.findAll();
    }

    // VALIDATE ID
    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }
    }
}
