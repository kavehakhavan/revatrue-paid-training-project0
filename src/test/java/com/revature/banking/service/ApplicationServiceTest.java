
package com.revature.banking.service;

import com.revature.banking.dto.AccountApplicationDTO;
import com.revature.banking.dto.UserDTO;
import com.revature.banking.repository.AccountDAO;
import com.revature.banking.repository.ApplicationDAO;
import com.revature.banking.repository.UserDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApplicationServiceTest {

    private ApplicationDAO applicationDAO;
    private AccountDAO accountDAO;
    private UserDAO userDAO;
    private ApplicationService applicationService;

    private UserDTO customer;
    private AccountApplicationDTO application;

    @BeforeEach
    void setUp() {

        applicationDAO = mock(ApplicationDAO.class);
        accountDAO = mock(AccountDAO.class);
        userDAO = mock(UserDAO.class);

        applicationService = new ApplicationService(
                applicationDAO, accountDAO, userDAO);

        customer = new UserDTO();
        customer.setUserId(1);
        customer.setRole("CUSTOMER");

        application = new AccountApplicationDTO();
        application.setApplicationId(10);
        application.setUserId(1);
        application.setAccountType("CHECKING");
        application.setStatus("PENDING");
    }

    // CONSTRUCTOR TESTS

    @Test
    void constructorRejectsNullDAO() {

        assertThrows(IllegalArgumentException.class,
                () -> new ApplicationService(
                        null, accountDAO, userDAO));

        assertThrows(IllegalArgumentException.class,
                () -> new ApplicationService(
                        applicationDAO, null, userDAO));

        assertThrows(IllegalArgumentException.class,
                () -> new ApplicationService(
                        applicationDAO, accountDAO, null));
    }

    // APPLICATION CREATION TESTS

    @Test
    void applyCheckingSuccess() {

        when(userDAO.findById(1)).thenReturn(customer);
        when(applicationDAO.save(any(AccountApplicationDTO.class)))
                .thenReturn(10);

        int applicationId = applicationService.apply(1, "CHECKING");

        assertEquals(10, applicationId);

        ArgumentCaptor<AccountApplicationDTO> captor =
                ArgumentCaptor.forClass(AccountApplicationDTO.class);

        verify(applicationDAO).save(captor.capture());

        AccountApplicationDTO saved = captor.getValue();

        assertEquals(1, saved.getUserId());
        assertEquals("CHECKING", saved.getAccountType());
        assertEquals("PENDING", saved.getStatus());
    }

    @Test
    void applySavingsSuccess() {

        when(userDAO.findById(1)).thenReturn(customer);
        when(applicationDAO.save(any(AccountApplicationDTO.class)))
                .thenReturn(11);

        assertEquals(11, applicationService.apply(1, "SAVINGS"));

        verify(applicationDAO).save(any(AccountApplicationDTO.class));
    }

    @Test
    void applyInvalidUserId() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.apply(0, "CHECKING"));

        verifyNoInteractions(userDAO, applicationDAO);
    }

    @Test
    void applyCustomerNotFound() {

        when(userDAO.findById(1)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.apply(1, "CHECKING"));

        verify(applicationDAO, never())
                .save(any(AccountApplicationDTO.class));
    }

    @Test
    void applyEmployeeNotAllowed() {

        customer.setRole("EMPLOYEE");

        when(userDAO.findById(1)).thenReturn(customer);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.apply(1, "CHECKING"));

        verify(applicationDAO, never())
                .save(any(AccountApplicationDTO.class));
    }

    @Test
    void applyInvalidAccountType() {

        when(userDAO.findById(1)).thenReturn(customer);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.apply(1, "BUSINESS"));

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.apply(1, null));

        verify(applicationDAO, never())
                .save(any(AccountApplicationDTO.class));
    }

    // READ TESTS

    @Test
    void getByIdSuccess() {

        when(applicationDAO.findById(10)).thenReturn(application);

        AccountApplicationDTO result =
                applicationService.getById(10);

        assertSame(application, result);
    }

    @Test
    void getByIdInvalid() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.getById(-1));
    }

    @Test
    void getByUserIdSuccess() {

        List<AccountApplicationDTO> applications =
                Arrays.asList(application);

        when(applicationDAO.findByUserId(1))
                .thenReturn(applications);

        assertEquals(1,
                applicationService.getByUserId(1).size());
    }

    @Test
    void getByUserIdInvalid() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.getByUserId(0));
    }

    @Test
    void getAllSuccess() {

        when(applicationDAO.findAll())
                .thenReturn(Arrays.asList(application));

        assertEquals(1, applicationService.getAll().size());
    }

    @Test
    void getPendingSuccess() {

        when(applicationDAO.findPending())
                .thenReturn(Arrays.asList(application));

        assertEquals(1, applicationService.getPending().size());
    }

    @Test
    void getPendingEmpty() {

        when(applicationDAO.findPending())
                .thenReturn(Collections.emptyList());

        assertTrue(applicationService.getPending().isEmpty());
    }

    // APPROVAL VALIDATION TEST

    @Test
    void approveInvalidId() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.approve(0));

        verifyNoInteractions(applicationDAO, accountDAO);
    }

    // DENIAL TESTS

    @Test
    void denySuccess() {

        when(applicationDAO.findById(10))
                .thenReturn(application);

        when(applicationDAO.update(application))
                .thenReturn(true);

        assertTrue(applicationService.deny(10));

        assertEquals("DENIED", application.getStatus());

        verify(applicationDAO).update(application);
    }

    @Test
    void denyApplicationNotFound() {

        when(applicationDAO.findById(10)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.deny(10));
    }

    @Test
    void denyAlreadyReviewedApplication() {

        application.setStatus("APPROVED");

        when(applicationDAO.findById(10))
                .thenReturn(application);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.deny(10));

        verify(applicationDAO, never())
                .update(any(AccountApplicationDTO.class));
    }

    @Test
    void denyInvalidId() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.deny(-1));
    }

    // DELETE TESTS

    @Test
    void deletePendingApplicationSuccess() {

        when(applicationDAO.findById(10))
                .thenReturn(application);

        when(applicationDAO.deleteById(10))
                .thenReturn(true);

        assertTrue(applicationService.delete(10));

        verify(applicationDAO).deleteById(10);
    }

    @Test
    void deleteApplicationNotFound() {

        when(applicationDAO.findById(10)).thenReturn(null);

        assertFalse(applicationService.delete(10));
    }

    @Test
    void deleteApprovedApplicationNotAllowed() {

        application.setStatus("APPROVED");

        when(applicationDAO.findById(10))
                .thenReturn(application);

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.delete(10));

        verify(applicationDAO, never()).deleteById(10);
    }

    @Test
    void deleteInvalidId() {

        assertThrows(IllegalArgumentException.class,
                () -> applicationService.delete(0));
    }
}
