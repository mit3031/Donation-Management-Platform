package com.ufund.models;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.models.*;

/**
 * JUnit test for the Need model.
 * Contains interal test cases that
 * need no checking for failure.
 * This is because validating input is not 
 * done in the Need.java file
 * 
 * @author Aidan Mayes Poduslo
 */

@Tag("Model-tier")
public class NeedTest {

    // temp
    static final String STRING_FORMAT = "Need{needID=%d, name='%s', quantity=%d, " +
    "price=%.2f, status=%d, category='%s'}";

    @Test
    public void testCreateNeed() {
        // Setup
        String expected_name = "Chips";
        int expected_quantity = 10;
        double expected_price = 3.99;
        int expected_status = 0; 
        // TODO: we dont have a formatting for category yet
        String expected_category = "Object"; 

        // Invoke
        Need need = new Need(expected_name, expected_quantity, 
        expected_price, expected_status, expected_category);

        // Analyze
        assertEquals(expected_name, need.getName());
        assertEquals(expected_quantity, need.getQuantity());
        assertEquals(expected_price, need.getPrice());
        assertEquals(expected_status, need.getStatus());
        assertEquals(expected_category, need.getCategory());
    }


    @Test
    public void testsetName() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);

        String expected_name = "Potato Chips";

        // Invoke
        need.setName(expected_name);

        // Analyze
        assertEquals(expected_name, need.getName());
    }


    @Test
    public void testsetQuantity() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);

        int expected_quantity = 20;

        // Invoke
        need.setQuantity(expected_quantity);

        // Analyze
        assertEquals(expected_quantity, need.getQuantity());
    }


    @Test
    public void testsetPrice() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);

        double expected_price = 4.99; // inflation

        // Invoke
        need.setPrice(expected_price);

        // Analyze
        assertEquals(expected_price, need.getPrice());
    }


    @Test
    public void testStatus() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);

        // TODO: Failure cases (numbers not 0 or 1 should properly fail)???
        int expected_status = 1;

        // Invoke
        need.setStatus(expected_status);

        // Analyze
        assertEquals(expected_status, need.getStatus());
    }


    @Test
    public void testsetCategory() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);

        String expected_category = "Service";

        // Invoke
        need.setCategory(expected_category);

        // Analyze
        assertEquals(expected_category, need.getCategory());
    }

    
    @Test
    public void testToString() {
        // Setup
        String name = "Chips";
        int quantity = 10;
        double price = 3.99;
        int status = 0; 
        String category = "Object"; 
        Need need = new Need(name, quantity, price, status, category);
        int needID = need.getNeedID();

        

        String expected_string = String.format(STRING_FORMAT, 
        needID, name, quantity, price, status, category);

        // Invoke
        String actual_string = need.toString();

        // Analyze
        assertEquals(expected_string, actual_string);
    }
}