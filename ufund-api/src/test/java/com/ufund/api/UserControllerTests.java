package com.ufund.api;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.ufund.api.UserController;
import com.ufund.models.RegisterRequest;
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
     * Test that getBalance() returns NOT_FOUND if the user does not exist.
     * @author Maximillian K. Beale
     * @author Aidan Mayes Poduslo
     * @author Marvynn Talusan
     */
    @Test
    public void testGetBalance_InvalidUser() throws Exception{
        when(userDAO.getUser(10)).thenReturn(null);

        ResponseEntity<Double> response = userController.getBalance(10);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    /**
     * Tests successful balance addition for existing user
     * @Author Marvynn Talusan
     */
    @Test
    void addBalance_ReturnsOk() throws Exception {

        User testUser = new User(1, "testUser", 1);
        int amount = 100;
        
        when(userDAO.getUser(testUser.getUserID())).thenReturn(testUser);
        when(userDAO.addBalance(testUser.getUserID(), amount)).thenReturn(true);

        ResponseEntity<Boolean> response = userController.addBalance(testUser.getUserID(), amount);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(userDAO).getUser(testUser.getUserID());
        verify(userDAO).addBalance(testUser.getUserID(), amount);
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
    @Test
    void testRegisterSuccess() {
        RegisterRequest request = new RegisterRequest("newUser", 1);
        User mockUser = new User(1, "newUser", 1);

        when(userService.register(request.getUsername(), request.getRole(), session)).thenReturn(mockUser);

        ResponseEntity<User> response = userController.register(request, session);

        assertEquals(200, response.getStatusCodeValue(), "Expected HTTP 200 OK");
        assertNotNull(response.getBody(), "User should be returned");
        assertEquals("newUser", response.getBody().getUsername(), "Usernames should match");
    }

    // Test registration when username already exists
    @Test
    void testRegisterUserAlreadyExists() {
        RegisterRequest request = new RegisterRequest("existingUser", 1);

        when(userService.register(request.getUsername(), request.getRole(), session)).thenReturn(null);

        ResponseEntity<User> response = userController.register(request, session);

        assertEquals(400, response.getStatusCodeValue(), "Expected HTTP 400 BAD REQUEST");
        assertNull(response.getBody(), "No user should be returned for duplicate username");
    }

    // Test when an exception occurs
    @Test
    void testRegisterExceptionHandling() {
        RegisterRequest request = new RegisterRequest("errorUser", 1);

        when(userService.register(anyString(), anyInt(), any())).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<User> response = userController.register(request, session);

        assertEquals(400, response.getStatusCodeValue(), "Expected HTTP 400 BAD REQUEST");
        assertNull(response.getBody(), "User should not be created if an exception occurs");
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

    /**
    * Tests successful subscription to programming lessons
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenValidUser_ReturnsOk() {
        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenReturn("Subscribed to Fund Programming Lessons");

        ResponseEntity<String> response = userController.subscribeToLessons(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Subscribed to Fund Programming Lessons", response.getBody());
        verify(subscriptionService).subscribeToLessons(1);
    }

    /**
    * Tests subscription attempt with non-existent user
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenUserNotFound_ReturnsNotFound() {
       
        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenReturn("User not found");
        
        ResponseEntity<String> response = userController.subscribeToLessons(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());
    }

    /**
    * Tests subscription attempt with insufficient balance
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenInsufficientBalance_ReturnsBadRequest() {
        
        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenReturn("Insufficient balance");

        ResponseEntity<String> response = userController.subscribeToLessons(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Insufficient balance", response.getBody());
    }

    /**
    * Tests duplicate subscription attempt
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenAlreadySubscribed_ReturnsBadRequest() {
        
        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenReturn("Already subscribed to lessons");

        ResponseEntity<String> response = userController.subscribeToLessons(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Already subscribed to lessons", response.getBody());
    }

    /**
    * Tests unexpected service response
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenUnknownResponse_ReturnsServerError() {
        
        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenReturn("Unknown response");

        ResponseEntity<String> response = userController.subscribeToLessons(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected error", response.getBody());
    }

    /**
    * Tests exception handling during subscription
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToLessons_WhenServiceThrowsException_ReturnsServerError() {

        when(subscriptionService.subscribeToLessons(anyInt()))
            .thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = userController.subscribeToLessons(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Internal error"));
    }

    /**
    * Tests successful subscription to fund upkeep service
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenValidUser_ReturnsOk() {

        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenReturn("Subscribed to Fund Upkeep");

        ResponseEntity<String> response = userController.subscribeToUpkeep(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Subscribed to Fund Upkeep", response.getBody());
        verify(subscriptionService).subscribeToUpkeep(1);
    }

    /**
    * Tests upkeep subscription for non-existent user
    *@Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenUserNotFound_ReturnsNotFound() {

        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenReturn("User not found");

        ResponseEntity<String> response = userController.subscribeToUpkeep(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());
    }

    /**
    * Tests upkeep subscription with insufficient funds
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenInsufficientBalance_ReturnsBadRequest() {

        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenReturn("Insufficient balance");

        ResponseEntity<String> response = userController.subscribeToUpkeep(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Insufficient balance", response.getBody());
    }

    /**
    * Tests duplicate upkeep subscription attempt
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenAlreadySubscribed_ReturnsConflict() {

        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenReturn("Already subscribed to upkeep");

        ResponseEntity<String> response = userController.subscribeToUpkeep(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Already subscribed to upkeep", response.getBody());
    }

    /**
    * Tests unexpected service response for upkeep subscription
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenUnknownResponse_ReturnsServerError() {
        
        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenReturn("Unknown status");

        ResponseEntity<String> response = userController.subscribeToUpkeep(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected error", response.getBody());
    }

    /**
    * Tests exception handling during upkeep subscription
    * @Author Marvynn Talusan
    */
    @Test
    void subscribeToUpkeep_WhenServiceThrowsException_ReturnsServerError() {

        when(subscriptionService.subscribeToUpkeep(anyInt()))
            .thenThrow(new RuntimeException("Database connection failed"));

        ResponseEntity<String> response = userController.subscribeToUpkeep(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().startsWith("Internal error"));
    }

    /**
     * Tests successful unsubscription from programming lessons
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenSubscribed_ReturnsOk() {

        when(subscriptionService.unsubscribeFromLessons(anyInt()))
            .thenReturn("Unsubscribed from Fund Programming Lessons");

        ResponseEntity<String> response = userController.unsubscribeFromLessons(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Unsubscribed from Fund Programming Lessons", response.getBody());
        verify(subscriptionService).unsubscribeFromLessons(1);
    }

    /**
     * Tests unsubscription for non-existent user
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenUserNotFound_ReturnsNotFound() {

        when(subscriptionService.unsubscribeFromLessons(anyInt()))
            .thenReturn("User not found");

        ResponseEntity<String> response = userController.unsubscribeFromLessons(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());
    }

    /**
     * Tests unsubscription when user wasn't subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenNotSubscribed_ReturnsBadRequest() {

        when(subscriptionService.unsubscribeFromLessons(anyInt()))
            .thenReturn("Already not subscribed to lessons");

        ResponseEntity<String> response = userController.unsubscribeFromLessons(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Already not subscribed to lessons", response.getBody());
    }

    /**
     * Tests exception handling during unsubscription
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenServiceThrowsException_ReturnsServerError() {

        when(subscriptionService.unsubscribeFromLessons(anyInt()))
            .thenThrow(new RuntimeException("Database timeout"));

        ResponseEntity<String> response = userController.unsubscribeFromLessons(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().startsWith("Internal error"));
    }

    /**
     * Tests unexpected service response handling
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenUnknownResponse_ReturnsOkByDefault() {

        when(subscriptionService.unsubscribeFromLessons(anyInt()))
            .thenReturn("Unexpected response");

        ResponseEntity<String> response = userController.unsubscribeFromLessons(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Unexpected response", response.getBody());
    }

    /**
     * Tests successful unsubscription from fund upkeep service  
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenSubscribed_ReturnsOk() {

        when(subscriptionService.unsubscribeFromUpkeep(anyInt()))
            .thenReturn("Unsubscribed from Fund Upkeep");

        ResponseEntity<String> response = userController.unsubscribeFromUpkeep(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Unsubscribed from Fund Upkeep", response.getBody());
        verify(subscriptionService).unsubscribeFromUpkeep(1);
    }

    /**
     * Tests unsubscription for non-existent user
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenUserNotFound_ReturnsNotFound() {

        when(subscriptionService.unsubscribeFromUpkeep(anyInt()))
            .thenReturn("User not found");

        ResponseEntity<String> response = userController.unsubscribeFromUpkeep(999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody());
    }

    /**
     * Tests unsubscription when user wasn't subscribed to upkeep
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenNotSubscribed_ReturnsBadRequest() {

        when(subscriptionService.unsubscribeFromUpkeep(anyInt()))
            .thenReturn("Already not subscribed to upkeep");

        ResponseEntity<String> response = userController.unsubscribeFromUpkeep(1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Already not subscribed to upkeep", response.getBody());
    }

    /**
     * Tests exception handling during upkeep unsubscription
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenServiceThrowsException_ReturnsServerError() {

        when(subscriptionService.unsubscribeFromUpkeep(anyInt()))
            .thenThrow(new RuntimeException("Database connection failed"));

        ResponseEntity<String> response = userController.unsubscribeFromUpkeep(1);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().startsWith("Internal error"));
    }

    /**
     * Tests handling of unexpected service responses
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenUnknownResponse_ReturnsOkByDefault() {

        when(subscriptionService.unsubscribeFromUpkeep(anyInt()))
            .thenReturn("Unexpected response");

        ResponseEntity<String> response = userController.unsubscribeFromUpkeep(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Unexpected response", response.getBody());
    }

}

