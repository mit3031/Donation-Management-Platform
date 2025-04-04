package com.ufund.api;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.ufund.api.UserController;
import com.ufund.models.User;
import com.ufund.service.UserService;
import com.ufund.service.SubscriptionService;
import com.ufund.dao.UserDAO;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class UserControllerTests {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private HttpSession session;

    @Mock
    private UserDAO userDAO;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userController = new UserController(userService,userDAO,subscriptionService);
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

    /**
     * Test that getBalance() returns the balance.
     * @author Maximillian K. Beale
     */
    @Test
    public void testGetBalance() throws Exception {
        User user = new User(1, "dumb", 1); 
        user.setBalance(100);
        when(userDAO.getUser(user.getUserID())).thenReturn(user);

        ResponseEntity<Double> response = userController.getBalance(user.getUserID());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(100.0, response.getBody());
    }

    /**
     * Test that getBalance() returns NOT_MODIFIED if the user does not exist.
     * @author Maximillian K. Beale
     * @author Aidan Mayes Poduslo
     */
    @Test
    public void testGetBalance_InvalidUser() throws Exception{
        when(userDAO.getUser(10)).thenReturn(null);

        ResponseEntity<Double> response = userController.getBalance(10);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    }

    /**
     * Test the addBalance() returns OK if everything is valid.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance() throws Exception{
        User user = new User(1, "dumb", 1); 

        when(userDAO.getUser(user.getUserID())).thenReturn(user);

        when(userDAO.addBalance(user.getUserID(),100)).thenReturn(true);


        ResponseEntity<Boolean> response = userController.addBalance(user.getUserID(),100);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userDAO,times(1)).addBalance(10,100);
    }

    /**
     * Test that addBalance() returns NOT_MODIFIED if the user is invalid.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance_InvalidUser() throws Exception{
        when(userDAO.getUser(-1)).thenReturn(null);
        when(userDAO.addBalance(-1,100)).thenReturn(false);


        ResponseEntity<Boolean> response = userController.addBalance(-1,100);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    }

    // /**
    //  * Test that addBalance() returns NOT_MODIFIED if the user is an admin.
    //  * @throws Exception
    //  * @author Maximillian K. Beale
    //  */
    // @Test
    // public void testAddBalance_Admin() throws Exception{
    //     when(session.getAttribute("UserID")).thenReturn(10);
    //     //when(session.getAttribute("Role")).thenReturn(2);
    //     when(userDAO.addBalance(10,100)).thenReturn(false);


    //     ResponseEntity<Boolean> response = userController.addBalance(session,100);

    //     assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    //     verify(userDAO,times(1)).addBalance(10,100);
    // }

    /**
     * Tests that addBalance() returns NOT_MODIFIED if the operation is invalid.
     * An operation is invalid if:
     *  1. the amount is negative
     *  2. the user is an Admin
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance_NegativeAmount() throws Exception{
        // we use whatever the user's id is. We could ignore it altogether as well.
        User user = new User(1, "dumb", 1); 
        
        when(userDAO.getUser(user.getUserID())).thenReturn(user);
        when(userDAO.addBalance(user.getUserID(),-100)).thenReturn(false);


        ResponseEntity<Boolean> response = userController.addBalance(user.getUserID(),-100);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
        verify(userDAO,times(1)).addBalance(user.getUserID(),-100);
    }

    /**
     * Tests that deductBalance() returns OK if everything is valid.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testDeductBalance() throws Exception{
        User user = new User(1, "dumb", 1); 

        when(userDAO.getUser(user.getUserID())).thenReturn(user);

        when(userDAO.deductBalance(user.getUserID(),100)).thenReturn(true);

        ResponseEntity<Boolean> response = userController.deductBalance(user.getUserID(),100);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userDAO,times(1)).deductBalance(user.getUserID(),100);
    }

    /**
     * Tests that deductBalance() returns NOT_MODIFIED if the user does not exist.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testDeductBalance_InvalidUser() throws Exception{
        when(userDAO.getUser(-1)).thenReturn(null);

        ResponseEntity<Boolean> response = userController.deductBalance(-1,100);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    }

    // /**
    //  * Tests that deductBalance() returns NOT_MODIFIED for admins.
    //  * @throws Exception
    //  * @author Maximillian K. Beale
    //  */
    // @Test
    // public void testDeductBalance_Admin() throws Exception{
    //     when(session.getAttribute("Usern")).thenReturn("Admin");
    //     when(session.getAttribute("Role")).thenReturn(2);
    //     when(userDAO.deductBalance("Admin",100)).thenReturn(false);


    //     ResponseEntity<Boolean> response = userController.deductBalance(session,100);

    //     assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    //     verify(userDAO,times(1)).deductBalance("Admin",100);
    // }

    /**
     * Tests that deductBalance() returns NOT_MODIFIED if the operation is invalid.
     * An operation is invalid if:
     *  1. the amount is negative
     *  2. the user is an Admin
     *  3. the amount > the balance
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testDeductBalance_NegativeAmount() throws Exception{
        // we use whatever the user's id is. We could ignore it altogether as well.
        User user = new User(1, "dumb", 1); 
        
        when(userDAO.getUser(user.getUserID())).thenReturn(user);
        when(userDAO.deductBalance(user.getUserID(),-100)).thenReturn(false);


        ResponseEntity<Boolean> response = userController.deductBalance(user.getUserID(),-100);

        assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
        verify(userDAO,times(1)).deductBalance(user.getUserID(),-100);
    }

    // /**
    //  * Tests that deductBalance() returns NOT_MODIFIED when the amount > the balance.
    //  * @throws Exception
    //  * @author Maximillian K. Beale
    //  */
    // @Test
    // public void testDeductBalance_NegativeBalance() throws Exception{
    //     when(session.getAttribute("Username")).thenReturn("karam");
    //     when(userDAO.deductBalance("karam",100)).thenReturn(false);

    //     ResponseEntity<Boolean> response = userController.deductBalance(session,100);
    //     assertEquals(HttpStatus.NOT_MODIFIED, response.getStatusCode());
    //     verify(userDAO,times(1)).deductBalance("karam",100);
    // }
}
