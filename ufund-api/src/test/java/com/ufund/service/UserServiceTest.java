package com.ufund.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.ufund.dao.BasketDAO;
import com.ufund.dao.UserDAO;
import com.ufund.models.Basket;
import com.ufund.models.User;
import com.ufund.service.UserService;

import jakarta.servlet.http.HttpSession;
import java.io.FileNotFoundException;
import java.io.IOException;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private BasketDAO basketDAO;

    @Mock
    private HttpSession session;

    private UserService userService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userDAO, basketDAO);
    }

    /**
     * Test login success when a valid user is returned
     * @Author Spencer Griebel
     * @throws FileNotFoundException
     * @throws JsonProcessingException
     */
    @Test
    public void testLoginSuccess() throws FileNotFoundException, JsonProcessingException {
        String username = "testUser";
        User user = mock(User.class);
        when(user.getUsername()).thenReturn(username);
        when(user.getRole()).thenReturn(1);
        when(user.getUserID()).thenReturn(42);
        when(userDAO.getUser(userDAO.getUserID(username))).thenReturn(user);

        User result = userService.login(username, session);

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        // Verify that the session was updated via the private storeSession method
        verify(session).setAttribute("Username", username);
        verify(session).setAttribute("Role", 1);
        verify(session).setAttribute("UserID", 42);
    }

    /**
     * Test login failure when a null user is returned
     * @Author Spencer Griebel
     * @Author Marvynn Talusan
     * @throws FileNotFoundException
     * @throws JsonProcessingException
     */
    @Test
    public void testLoginFailureNull() throws FileNotFoundException, JsonProcessingException{
        String username = "nonExistingUser";
        when(userDAO.getUserID(username)).thenThrow(new FileNotFoundException("User not found"));
        when(userDAO.getUser(anyInt())).thenReturn(null);
        
        User result = userService.login(username, session);
        
        assertNull(result);
        verify(userDAO).getUserID(username);
        verify(userDAO, never()).getUser(anyInt());
    }

    /**
     * Test login when FileNotFoundException is thrown from the DAO
     * @Author Spencer Griebel
     * @throws Exception
     */
    @Test
    public void testLoginFileNotFoundException() throws Exception {
        String username = "fileNotFoundUser";
        when(userDAO.getUser(userDAO.getUserID(username))).thenThrow(new FileNotFoundException("File not found"));

        User result = userService.login(username, session);

        assertNull(result);
        verify(session, never()).setAttribute(anyString(), any());
    }

    /**
     * Test login when JsonProcessingException is thrown from the DAO
     * @Author Spencer Griebel
     * @throws Exception
     */
    @Test
    public void testLoginJsonProcessingException() throws Exception {
        String username = "jsonErrorUser";
        // JsonProcessingException is abstract so we create an anonymous subclass instance.
        when(userDAO.getUser(userDAO.getUserID(username))).thenThrow(new JsonProcessingException("Json error") {
            private static final long serialVersionUID = 1L;
        });

        User result = userService.login(username, session);

        assertNull(result);
        verify(session, never()).setAttribute(anyString(), any());
    }

    /**
     * Test that register returns null when username already exists.
     * @Author Marvynn Talusan
     */
    @Test
    void testRegister_ExistingUser() throws FileNotFoundException, JsonProcessingException {
        // Setup
        String username = "Uncle Iroh";
        User existingUser = new User(1,username, 1);
        when(userDAO.checkUsername(username)).thenReturn(existingUser);

        // Execute
        User result = userService.register(username, 1, session);

        // Verify
        assertNull(result);
        verify(userDAO, never()).createUser(any());
    }

    /**
     * Test that register returns null when username already exists.
     * @Author Marvynn Talusan
     */
    @Test
    public void testCreateUser_UsernameAlreadyExists()throws IOException {
        String username = "Toph";
        int role = 1;

        // Simulate username check failure 
        when(userDAO.getNextID()).thenReturn(1);
        doThrow(new RuntimeException("User already exists")).when(userDAO).createUser(any(User.class));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            userService.createUser(username, role, session);
        });

        verify(userDAO).createUser(any(User.class));
        verify(basketDAO, never()).addBasket(any());
    }
}
