package com.ufund.models;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests for the Basket model.
 * @author Maximillian K. Beale
 */
@Tag("Model-tier")
public class UserTest {
    
    private User user;

    @BeforeEach
    void setUp() {
        user = new User(1, "testUser", 1); // role 1 = helper
        user.setBalance(100.00); // Initialize with balance
    }

    @Test
    public void testCreateUser(){
        String username = "karam";
        int role = 1;

        User user = new User(1, username,role);

        assertTrue(user.getUserID()>-1);
        assertEquals(username, user.getUsername());
        assertEquals(role,user.getRole());
        assertEquals(0.0,user.getBalance());
    }

    @Test
    public void testSetUserID(){
        User user = new User(1, "karam",1);

        user.setUserID(20);

        assertEquals(20,user.getUserID());
    }

    @Test
    public void testToString(){
        User user = new User(1, "karam",1);

        user.setBalance(100);

        assertEquals(100, user.getBalance());
    }

    /**
    * Tests that new users are not subscribed to programming lessons by default
    * @Author Marvynn Talusan
    */
    @Test
    void programmingLessonsDefaultFalse() {
        assertFalse(user.isSubscribedToProgrammingLessons(), 
            "New users should not be subscribed by default");
    }

    /**
    * Tests setting programming lessons subscription to true
    * @Author Marvynn Talusan
    */
    @Test
    void setProgrammingLessonsTrue() {
        user.setSubscribedToProgrammingLessons(true);
        assertTrue(user.isSubscribedToProgrammingLessons(),
            "Should return true after subscription");
    }

    /**
    * Tests unsubscribing from programming lessons after being subscribed
    * @Author Marvynn Talusan
    */
    @Test
    void setProgrammingLessonsFalse() {
        user.setSubscribedToProgrammingLessons(true); // First subscribe
        user.setSubscribedToProgrammingLessons(false); // Then unsubscribe
        assertFalse(user.isSubscribedToProgrammingLessons(),
            "Should return false after unsubscription");
    }

    /**
    * Tests that new users are not subscribed to upkeep by default
    * @Author Marvynn Talusan
    */
    @Test
    void upkeepDefaultFalse() {
        assertFalse(user.isSubscribedToUpkeep(),
            "New users should not be subscribed by default");
    }

    /**
    * Tests setting upkeep subscription to true
    * @Author Marvynn Talusan
    */
    @Test
    void setUpkeepTrue() {
        user.setSubscribedToUpkeep(true);
        assertTrue(user.isSubscribedToUpkeep(),
            "Should return true after subscription");
    }

    /**
    * Tests unsubscribing from upkeep after being subscribed
    * @Author Marvynn Talusan
    */
    @Test
    void setUpkeepFalse() {
        user.setSubscribedToUpkeep(true); // First subscribe
        user.setSubscribedToUpkeep(false); // Then unsubscribe
        assertFalse(user.isSubscribedToUpkeep(),
            "Should return false after unsubscription");
    }

    /**
    * Tests multiple subscription changes to verify independent behavior
    * @Author Marvynn Talusan
    */
    @Test
    void multipleSubscriptionChanges() {
        user.setSubscribedToProgrammingLessons(true);
        user.setSubscribedToUpkeep(true);
        user.setSubscribedToProgrammingLessons(false);
        
        assertAll(
            () -> assertFalse(user.isSubscribedToProgrammingLessons(),
                "Programming lessons should be unsubscribed"),
            () -> assertTrue(user.isSubscribedToUpkeep(),
                "Upkeep should remain subscribed")
        );
    }
}
