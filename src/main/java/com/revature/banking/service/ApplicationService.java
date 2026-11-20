
package com.revature.banking.service;

import com.revature.banking.dto.AccountApplicationDTO;
import com.revature.banking.dto.AccountDTO;
import com.revature.banking.dto.UserDTO;
import com.revature.banking.repository.AccountDAO;
import com.revature.banking.repository.ApplicationDAO;
import com.revature.banking.repository.UserDAO;

import com.revature.banking.util.DatabaseConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.util.List;

public class ApplicationService {

    private final ApplicationDAO applicationDAO;
    private final AccountDAO accountDAO;
    private final UserDAO userDAO;

    // DEFAULT CONSTRUCTOR
    public ApplicationService() {
        this(new ApplicationDAO(), new AccountDAO(), new UserDAO());
    }

    // CONSTRUCTOR FOR TESTING
    public ApplicationService(ApplicationDAO applicationDAO,
                              AccountDAO accountDAO,
                              UserDAO userDAO) {

        if (applicationDAO == null || accountDAO == null || userDAO == null) {
            throw new IllegalArgumentException("DAOs cannot be null");
        }

        this.applicationDAO = applicationDAO;
        this.accountDAO = accountDAO;
        this.userDAO = userDAO;
    }

    // CREATE APPLICATION
    public int apply(int userId, String accountType) {

        validateId(userId);

        UserDTO user = userDAO.findById(userId);

        if (user == null || !"CUSTOMER".equals(user.getRole())) {
            throw new IllegalArgumentException("Invalid customer");
        }

        if (!"CHECKING".equals(accountType) &&
                !"SAVINGS".equals(accountType)) {
            throw new IllegalArgumentException("Invalid account type");
        }

        AccountApplicationDTO application = new AccountApplicationDTO();

        application.setUserId(userId);
        application.setAccountType(accountType);
        application.setStatus("PENDING");

        return applicationDAO.save(application);
    }

    // READ APPLICATION BY ID
    public AccountApplicationDTO getById(int applicationId) {

        validateId(applicationId);

        return applicationDAO.findById(applicationId);
    }

    // READ APPLICATIONS BY USER
    public List<AccountApplicationDTO> getByUserId(int userId) {

        validateId(userId);

        return applicationDAO.findByUserId(userId);
    }

    // READ ALL APPLICATIONS
    public List<AccountApplicationDTO> getAll() {

        return applicationDAO.findAll();
    }

    // READ PENDING APPLICATIONS
    public List<AccountApplicationDTO> getPending() {

        return applicationDAO.findPending();
    }


    // APPROVE APPLICATION ATOMICALLY
    public int approve(int applicationId) {

        validateId(applicationId);

        try (Connection connection =
                     DatabaseConnectionFactory.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // STEP 1: LOCK AND READ APPLICATION
                AccountApplicationDTO application =
                        applicationDAO.findByIdForUpdate(
                                connection, applicationId);

                validatePending(application);

                // STEP 2: PREPARE NEW ACCOUNT
                AccountDTO account = new AccountDTO();

                account.setUserId(application.getUserId());
                account.setApplicationId(applicationId);

                account.setAccountNumber(
                        String.format("10%08d", applicationId));

                account.setAccountType(
                        application.getAccountType());

                account.setBalance(new BigDecimal("0.00"));
                account.setStatus("ACTIVE");

                // STEP 3: CREATE ACCOUNT
                int accountId =
                        accountDAO.save(connection, account);

                // STEP 4: APPROVE APPLICATION
                boolean updated =
                        applicationDAO.updateStatus(
                                connection,
                                applicationId,
                                "APPROVED");

                if (!updated) {
                    throw new IllegalStateException(
                            "Failed to update application status");
                }

                // STEP 5: COMMIT BOTH CHANGES
                connection.commit();

                return accountId;

            } catch (SQLException | RuntimeException e) {

                // UNDO BOTH CHANGES IF ANYTHING FAILS
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Error approving application", e);
        }
    }


    // DENY APPLICATION
    public boolean deny(int applicationId) {

        validateId(applicationId);

        AccountApplicationDTO application =
                applicationDAO.findById(applicationId);

        validatePending(application);

        application.setStatus("DENIED");

        return applicationDAO.update(application);
    }

    // DELETE PENDING APPLICATION
    public boolean delete(int applicationId) {

        validateId(applicationId);

        AccountApplicationDTO application =
                applicationDAO.findById(applicationId);

        if (application == null) {
            return false;
        }

        validatePending(application);

        return applicationDAO.deleteById(applicationId);
    }

    // VALIDATE ID
    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }
    }

    // VALIDATE APPLICATION STATUS
    private void validatePending(AccountApplicationDTO application) {

        if (application == null) {
            throw new IllegalArgumentException("Application not found");
        }

        if (!"PENDING".equals(application.getStatus())) {
            throw new IllegalArgumentException(
                    "Application has already been reviewed"
            );
        }
    }
}