package com.ufund.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.ufund.dao.UserDAO;
import com.ufund.models.User;
import com.ufund.service.SubscriptionService;

import jakarta.servlet.http.HttpSession;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class SubscriptionServiceTest {
    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private SubscriptionService subscriptionService;
    
    private final ConcurrentHashMap<Integer, User> userMap = new ConcurrentHashMap<>();


    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        MockitoAnnotations.openMocks(this);
        
        // Setup test users
        User subscribedUser = new User(1, "subscribedUser", 1);
        subscribedUser.setBalance(100.00);
        subscribedUser.setSubscribedToProgrammingLessons(true);
        subscribedUser.setSubscribedToUpkeep(true);
        
        User unsubscribedUser = new User(2, "unsubscribedUser", 1);
        unsubscribedUser.setBalance(50.00);
        
        User lowBalanceUser = new User(3, "lowBalanceUser", 1);
        lowBalanceUser.setBalance(1.00);
        
        userMap.putAll(Map.of(
            1, subscribedUser,
            2, unsubscribedUser,
            3, lowBalanceUser
        ));
        
        // Inject test map into service (using reflection for testing)
        try {
            var field = SubscriptionService.class.getDeclaredField("userMap");
            field.setAccessible(true);
            field.set(subscriptionService, userMap);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject test user map", e);
        }
    }

    /**
     * Tests successful subscription when user exists, isn't subscribed, and has sufficient balance
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToLessons_WithValidUser_SubscribesSuccessfully() {
        // Setup
        User testUser = new User(1, "testUser", 1);
        testUser.setBalance(10.00);
        userMap.put(1, testUser);
        
        when(userDAO.updateUser(any())).thenReturn(true);

        // Execute
        String result = subscriptionService.subscribeToLessons(1);

        // Verify
        assertEquals("Subscribed to Fund Programming Lessons", result);
        assertTrue(testUser.isSubscribedToProgrammingLessons());
        assertEquals(5.00, testUser.getBalance());
    }

    /**
     * Tests subscription attempt when user doesn't exist
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToLessons_WithNonexistentUser_ReturnsNotFound() {
        String result = subscriptionService.subscribeToLessons(999);
        
        assertEquals("User not found", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests subscription attempt when user is already subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToLessons_WhenAlreadySubscribed_ReturnsConflict() {
        User subscribedUser = new User(2, "subscribedUser", 1);
        subscribedUser.setSubscribedToProgrammingLessons(true);
        userMap.put(2, subscribedUser);

        String result = subscriptionService.subscribeToLessons(2);
        
        assertEquals("Already subscribed to lessons", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests subscription attempt with insufficient balance
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToLessons_WithInsufficientFunds_Rejects() {
        User poorUser = new User(3, "poorUser", 1);
        poorUser.setBalance(1.00);
        userMap.put(3, poorUser);

        String result = subscriptionService.subscribeToLessons(3);
        
        assertEquals("Insufficient balance", result);
        assertFalse(poorUser.isSubscribedToProgrammingLessons());
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests successful upkeep subscription with valid user and sufficient balance  
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToUpkeep_WithValidUser_SubscribesSuccessfully() {

        User testUser = new User(1, "testUser", 1);
        testUser.setBalance(30.00);
        userMap.put(1, testUser);
        when(userDAO.updateUser(any())).thenReturn(true);

        String result = subscriptionService.subscribeToUpkeep(1);

        assertEquals("Subscribed to Fund Upkeep", result);
        assertTrue(testUser.isSubscribedToUpkeep());
        assertEquals(10.00, testUser.getBalance(), 0.001);
    }

    /**
     * Tests upkeep subscription for non-existent user
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToUpkeep_WhenUserNotFound_ReturnsNotFound() {

        String result = subscriptionService.subscribeToUpkeep(999);

        assertEquals("User not found", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests upkeep subscription when already subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToUpkeep_WhenAlreadySubscribed_ReturnsConflict() {

        User subscribedUser = new User(2, "subscribedUser", 1);
        subscribedUser.setSubscribedToUpkeep(true);
        userMap.put(2, subscribedUser);

        String result = subscriptionService.subscribeToUpkeep(2);

        assertEquals("Already subscribed to upkeep", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests upkeep subscription with insufficient funds
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToUpkeep_WithInsufficientBalance_Rejects() {

        User poorUser = new User(3, "poorUser", 1);
        poorUser.setBalance(15.00);
        userMap.put(3, poorUser);

        String result = subscriptionService.subscribeToUpkeep(3);

        assertEquals("Insufficient balance", result);
        assertFalse(poorUser.isSubscribedToUpkeep());
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests boundary condition with exact required balance
     * @Author Marvynn Talusan
     */
    @Test
    void subscribeToUpkeep_WithExactBalance_Succeeds() {

        User boundaryUser = new User(5, "boundaryUser", 1);
        boundaryUser.setBalance(20.00);
        userMap.put(5, boundaryUser);
        when(userDAO.updateUser(any())).thenReturn(true);

        String result = subscriptionService.subscribeToUpkeep(5);

        assertEquals("Subscribed to Fund Upkeep", result);
        assertEquals(0.00, boundaryUser.getBalance(), 0.001);
    }

    /**
     * Tests successful unsubscription when user exists and is subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenSubscribed_UnsubscribesSuccessfully() {

        User subscribedUser = new User(1, "subscribedUser", 1);
        subscribedUser.setSubscribedToProgrammingLessons(true);
        userMap.put(1, subscribedUser);
        when(userDAO.updateUser(any())).thenReturn(true);

        String result = subscriptionService.unsubscribeFromLessons(1);

        assertEquals("Unsubscribed from Fund Programming Lessons", result);
        assertFalse(subscribedUser.isSubscribedToProgrammingLessons());
    }

    /**
     * Tests unsubscription attempt for non-existent user
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenUserNotFound_ReturnsNotFound() {

        String result = subscriptionService.unsubscribeFromLessons(999);

        assertEquals("User not found", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests unsubscription when user isn't subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenNotSubscribed_ReturnsConflict() {

        User unsubscribedUser = new User(2, "unsubscribedUser", 1);
        userMap.put(2, unsubscribedUser);

        String result = subscriptionService.unsubscribeFromLessons(2);

        assertEquals("Already not subscribed to lessons", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests unsubscription maintains other subscription states
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromLessons_WhenAlsoSubscribedToUpkeep_PreservesUpkeep() {

        User dualSubscribedUser = new User(4, "dualSubscribedUser", 1);
        dualSubscribedUser.setSubscribedToProgrammingLessons(true);
        dualSubscribedUser.setSubscribedToUpkeep(true);
        userMap.put(4, dualSubscribedUser);

        String result = subscriptionService.unsubscribeFromLessons(4);

        assertEquals("Unsubscribed from Fund Programming Lessons", result);
        assertFalse(dualSubscribedUser.isSubscribedToProgrammingLessons());
        assertTrue(dualSubscribedUser.isSubscribedToUpkeep());
    }

    /**
     * Tests successful upkeep unsubscription for subscribed user  
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenSubscribed_UnsubscribesSuccessfully() {

        User subscribedUser = new User(1, "subscribedUser", 1);
        subscribedUser.setSubscribedToUpkeep(true);
        userMap.put(1, subscribedUser);
        when(userDAO.updateUser(any())).thenReturn(true);

        String result = subscriptionService.unsubscribeFromUpkeep(1);

        assertEquals("Unsubscribed from Fund Upkeep", result);
        assertFalse(subscribedUser.isSubscribedToUpkeep());
    }

    /**
     * Tests upkeep unsubscription for non-existent user
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenUserNotFound_ReturnsNotFound() {

        String result = subscriptionService.unsubscribeFromUpkeep(999);

        assertEquals("User not found", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests upkeep unsubscription when not subscribed
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenNotSubscribed_ReturnsConflict() {

        User unsubscribedUser = new User(2, "unsubscribedUser", 1);
        userMap.put(2, unsubscribedUser);

        String result = subscriptionService.unsubscribeFromUpkeep(2);

        assertEquals("Already not subscribed to upkeep", result);
        verify(userDAO, never()).updateUser(any());
    }

    /**
     * Tests upkeep unsubscription preserves other subscriptions
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_WhenAlsoSubscribedToLessons_PreservesLessons() {

        User dualSubscribedUser = new User(4, "dualSubscribedUser", 1);
        dualSubscribedUser.setSubscribedToUpkeep(true);
        dualSubscribedUser.setSubscribedToProgrammingLessons(true);
        userMap.put(4, dualSubscribedUser);

        String result = subscriptionService.unsubscribeFromUpkeep(4);

        assertEquals("Unsubscribed from Fund Upkeep", result);
        assertFalse(dualSubscribedUser.isSubscribedToUpkeep());
        assertTrue(dualSubscribedUser.isSubscribedToProgrammingLessons());
    }

    /**
     * Tests unsubscription maintains user balance unchanged
     * @Author Marvynn Talusan
     */
    @Test
    void unsubscribeFromUpkeep_DoesNotModifyBalance() {

        User subscribedUser = new User(5, "subscribedUser", 1);
        subscribedUser.setSubscribedToUpkeep(true);
        subscribedUser.setBalance(50.00);
        userMap.put(5, subscribedUser);

        subscriptionService.unsubscribeFromUpkeep(5);

        assertEquals(50.00, subscribedUser.getBalance(), 0.001);
    }

    /**
     * Tests successful deduction for users subscribed to both services with sufficient funds
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WhenSubscribedToBothServices_ChargesCorrectAmount() {

        User dualSubscriber = new User(1, "dualUser", 1);
        dualSubscriber.setBalance(30.00);
        dualSubscriber.setSubscribedToProgrammingLessons(true);
        dualSubscriber.setSubscribedToUpkeep(true);
        userMap.put(1, dualSubscriber);

        subscriptionService.deductSubscriptions();

        assertEquals(5.00, dualSubscriber.getBalance(), 0.001); // 30 - 5 - 20
        assertTrue(dualSubscriber.isSubscribedToProgrammingLessons());
        assertTrue(dualSubscriber.isSubscribedToUpkeep());
    }

    /**
     * Tests automatic unsubscription when balance is insufficient for lessons
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WhenInsufficientForLessons_Unsubscribes() {

        User marginalUser = new User(2, "marginalUser", 1);
        marginalUser.setBalance(4.00);
        marginalUser.setSubscribedToProgrammingLessons(true);
        userMap.put(2, marginalUser);

        subscriptionService.deductSubscriptions();

        assertEquals(4.00, marginalUser.getBalance(), 0.001); // Balance unchanged
        assertFalse(marginalUser.isSubscribedToProgrammingLessons());
    }

    /**
     * Tests automatic unsubscription when balance is insufficient for upkeep
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WhenInsufficientForUpkeep_Unsubscribes() {

        User marginalUser = new User(3, "marginalUser", 1);
        marginalUser.setBalance(19.00);
        marginalUser.setSubscribedToUpkeep(true);
        userMap.put(3, marginalUser);

        subscriptionService.deductSubscriptions();

        assertEquals(19.00, marginalUser.getBalance(), 0.001); // Balance unchanged
        assertFalse(marginalUser.isSubscribedToUpkeep());
    }

    /**
     * Tests no action taken for unsubscribed users
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WhenNotSubscribed_NoChangesMade() {

        User unsubscribedUser = new User(4, "unsubscribedUser", 1);
        unsubscribedUser.setBalance(10.00);
        userMap.put(4, unsubscribedUser);

        subscriptionService.deductSubscriptions();

        assertEquals(10.00, unsubscribedUser.getBalance(), 0.001);
        verify(userDAO, never()).updateUser(unsubscribedUser);
    }

    /**
     * Tests exact balance boundary condition for lessons
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WithExactLessonBalance_Succeeds() {

        User boundaryUser = new User(7, "boundaryUser", 1);
        boundaryUser.setBalance(5.00);
        boundaryUser.setSubscribedToProgrammingLessons(true);
        userMap.put(7, boundaryUser);

        subscriptionService.deductSubscriptions();

        assertEquals(0.00, boundaryUser.getBalance(), 0.001);
        assertTrue(boundaryUser.isSubscribedToProgrammingLessons());
    }

    /**
     * Tests exact balance boundary condition for upkeep
     * @Author Marvynn Talusan
     */
    @Test
    void deductSubscriptions_WithExactUpkeepBalance_Succeeds() {

        User boundaryUser = new User(8, "boundaryUser", 1);
        boundaryUser.setBalance(20.00);
        boundaryUser.setSubscribedToUpkeep(true);
        userMap.put(8, boundaryUser);

        subscriptionService.deductSubscriptions();

        assertEquals(0.00, boundaryUser.getBalance(), 0.001);
        assertTrue(boundaryUser.isSubscribedToUpkeep());
    }

}
