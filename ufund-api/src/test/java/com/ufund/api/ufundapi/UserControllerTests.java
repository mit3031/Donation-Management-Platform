package com.ufund.api.ufundapi;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.ufund.api.UserController;
import com.ufund.models.User;
import com.ufund.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class UserControllerTests {

    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private HttpSession session;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userController = new UserController(userService);
    }

    /**
     * Test the login returns when a user exists
     * @Author Spencer Griebel
     */
    @Test
    public void testLoginSuccess() {
        String input = "username=anything";
        User user = new User();
        // When splitting, "username=anything" becomes "username".
        when(userService.login("username", session)).thenReturn(user);

        ResponseEntity<User> response = userController.login(input, session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(user, response.getBody());
        verify(userService).login("username", session);
    }

    /**
     * Test login when UserService.login returns null
     * @Author Spencer Griebel
     */
    @Test
    public void testLoginFailureNull() {
        String input = "username=anything";
        when(userService.login("username", session)).thenReturn(null);

        ResponseEntity<User> response = userController.login(input, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(userService).login("username", session);
    }

    /**
     * Test login when UserService.login throws an Exception.
     * @Author Spencer Griebel
    */
    @Test
    public void testLoginException() {
        String input = "username=anything";
        when(userService.login("username", session)).thenThrow(new RuntimeException("error"));

        ResponseEntity<User> response = userController.login(input, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(userService).login("username", session);
    }

    /**
     * Test getUsername when the "Username" attribute is present
     * @Author Spencer Griebel
     */
    @Test
    public void testGetUsernamePresent() {
        when(session.getAttribute("Username")).thenReturn("testUser");

        ResponseEntity<String> response = userController.getUsername(session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("testUser", response.getBody());
    }

    /**
     * Test getUsername when the "Username" attribute is missing
     * @Author Spencer Griebel
     */
    @Test
    public void testGetUsernameNotPresent() {
        when(session.getAttribute("Username")).thenReturn(null);

        ResponseEntity<String> response = userController.getUsername(session);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("", response.getBody());
    }

    /**
     * Test getRole when the "Role" attribute is present
     * @Author Spencer Griebel
     */
    @Test
    public void testGetRolePresent() {
        when(session.getAttribute("Role")).thenReturn(1);

        ResponseEntity<Integer> response = userController.getRole(session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody());
    }

    /**
     * Test getRole when the "Role" attribute is missing
     * @Author Spencer Griebel
     */
    @Test
    public void testGetRoleNotPresent() {
        when(session.getAttribute("Role")).thenReturn(null);

        ResponseEntity<Integer> response = userController.getRole(session);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(-1, response.getBody());
    }

    /**
     * Test getId when the "UserId" attribute is present
     * @Author Spencer Griebel
     */
    @Test
    public void testGetIdPresent() {
        when(session.getAttribute("UserId")).thenReturn(10);

        ResponseEntity<Integer> response = userController.getId(session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(10, response.getBody());
    }

    /**
     * Test getId when the "UserId" attribute is missing
     * @Author Spencer Griebel
     */
    @Test
    public void testGetIdNotPresent() {
        when(session.getAttribute("UserId")).thenReturn(null);

        ResponseEntity<Integer> response = userController.getId(session);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(-1, response.getBody());
    }

    /**
     * Test logout ensuring that session.invalidate() is called.
     * @Author Spencer Griebel
     */
    @Test
    public void testLogout() {
        ResponseEntity<Boolean> response = userController.logout(session);

        verify(session).invalidate();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
    }
}
