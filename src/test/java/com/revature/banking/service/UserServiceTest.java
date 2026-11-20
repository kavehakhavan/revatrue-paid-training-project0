
package com.revature.banking.service;

import com.revature.banking.dto.UserDTO;
import com.revature.banking.repository.UserDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserDAO userDAO;
    private UserService userService;
    private UserDTO user;

    @BeforeEach
    void setUp() {
        userDAO = mock(UserDAO.class);
        userService = new UserService(userDAO);

        user = new UserDTO();
        user.setUserId(1);
        user.setUsername("john123");
        user.setPassword("password123");
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setEmail("john@example.com");
        user.setRole("CUSTOMER");
    }

    // REGISTRATION TESTS
    @Test
    void registerSuccess() {
        when(userDAO.findByUsername("john123")).thenReturn(null);
        when(userDAO.save(user)).thenReturn(1);

        int userId = userService.register(user);

        assertEquals(1, userId);
        assertEquals("CUSTOMER", user.getRole());
        verify(userDAO).save(user);
    }

    @Test
    void registerDuplicateUsername() {
        when(userDAO.findByUsername("john123")).thenReturn(user);

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));

        verify(userDAO, never()).save(any(UserDTO.class));
    }

    @Test
    void registerNullUser() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.register(null));
    }

    @Test
    void registerInvalidEmail() {
        user.setEmail("invalidemail");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    @Test
    void registerMissingUsername() {
        user.setUsername("");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    @Test
    void registerMissingPassword() {
        user.setPassword("");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    @Test
    void registerMissingFirstName() {
        user.setFirstName("");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    @Test
    void registerMissingLastName() {
        user.setLastName("");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    @Test
    void registerMissingEmail() {
        user.setEmail("");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register(user));
    }

    // LOGIN TESTS
    @Test
    void loginSuccess() {
        when(userDAO.findByUsername("john123")).thenReturn(user);

        UserDTO result =
                userService.login("john123", "password123");

        assertEquals(user, result);
    }

    @Test
    void loginWrongPassword() {
        when(userDAO.findByUsername("john123")).thenReturn(user);

        assertThrows(IllegalArgumentException.class,
                () -> userService.login("john123", "wrong"));
    }

    @Test
    void loginUserNotFound() {
        when(userDAO.findByUsername("unknown")).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> userService.login("unknown", "password123"));
    }

    @Test
    void loginMissingCredentials() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.login("", ""));

        assertThrows(IllegalArgumentException.class,
                () -> userService.login(null, "password123"));
    }

    // READ TESTS
    @Test
    void getUserByIdSuccess() {
        when(userDAO.findById(1)).thenReturn(user);

        UserDTO result = userService.getUserById(1);

        assertEquals(user, result);
    }

    @Test
    void getUserByIdInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.getUserById(0));
    }

    @Test
    void getAllUsersSuccess() {
        List<UserDTO> users = Arrays.asList(user);

        when(userDAO.findAll()).thenReturn(users);

        assertEquals(1, userService.getAllUsers().size());
    }

    // UPDATE TESTS
    @Test
    void updateUserSuccess() {
        when(userDAO.findById(1)).thenReturn(user);
        when(userDAO.update(user)).thenReturn(true);

        assertTrue(userService.updateUser(user));

        verify(userDAO).update(user);
    }

    @Test
    void updateUserNotFound() {
        when(userDAO.findById(1)).thenReturn(null);

        assertFalse(userService.updateUser(user));
    }

    @Test
    void updateUserInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(null));
    }

    @Test
    void updateUserPreservesRole() {
        UserDTO existing = new UserDTO();
        existing.setRole("CUSTOMER");

        user.setRole("EMPLOYEE");

        when(userDAO.findById(1)).thenReturn(existing);
        when(userDAO.update(user)).thenReturn(true);

        assertTrue(userService.updateUser(user));
        assertEquals("CUSTOMER", user.getRole());
    }

    // DELETE TESTS
    @Test
    void deleteUserSuccess() {
        when(userDAO.deleteById(1)).thenReturn(true);

        assertTrue(userService.deleteUser(1));
    }

    @Test
    void deleteUserInvalidId() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser(-1));
    }

    // CONSTRUCTOR TEST
    @Test
    void constructorRejectsNullDAO() {
        assertThrows(IllegalArgumentException.class,
                () -> new UserService(null));
    }
}
