package com.ufund.models;

import org.junit.jupiter.api.*;
import com.ufund.Models.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.refEq;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * JUnit test for the Receiver model.
 * Tests constructor and toString.
 * Setters have no complex logic so
 * these functions do not need to be tested. 
 * @author Aidan Mayes Poduslo
 */

@Tag("Model-tier")
public class ReceiverTest {

    static final String STRING_FORMAT = "Receiver{Name='%s', " + 
    "Alias='%s', Number='%s', Area='%s'}";

    @Test
    public void testCreateReceiver() {
        // Setup
        String expected_name = "John Programmer";
        String expected_alias = "Mr.Grammer";
        String expected_number = "111-234-111";
        Area expected_Area = new Area("Homelessville", "NY", "Monroe", 1, "USA");

        // Invoke
        Receiver receiver = new Receiver(expected_name, expected_alias, expected_number, expected_Area);

        // Analyze
        assertEquals(expected_name, receiver.getName());
        assertEquals(expected_alias, receiver.getAlias());
        assertEquals(expected_number, receiver.getNumber());
        assertEquals(expected_Area, receiver.getArea());
    }

    
    @Test
    public void testToString() {
        // Setup
        String expected_name = "John Programmer";
        String expected_alias = "Mr.Grammer";
        String expected_number = "111-234-111";
        Area expected_Area = new Area("Homelessville", "NY", "Monroe", 1, "USA");

        String expected_string = String.format(STRING_FORMAT, 
        expected_name, expected_alias, expected_number, expected_Area );

        // Invoke
        Receiver receiver = new Receiver(expected_name, expected_alias, expected_number, expected_Area);

        String actual_string = receiver.toString();

        // Analyze
        assertEquals(expected_string, actual_string);
    }
}
