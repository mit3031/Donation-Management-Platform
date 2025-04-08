package com.ufund.models;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests for the Basket model.
 * @author Maximillian K. Beale
 */
@Tag("Model-tier")
public class UserTest {
    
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
}
