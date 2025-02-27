package com.ufund.models;

import org.junit.jupiter.api.*;
import com.ufund.Models.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.refEq;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * JUnit test for the Area model.
 * Tests constructor and toString.
 * Setters have no complex logic so
 * these functions do not need to be tested. 
 * @author Aidan Mayes Poduslo
 */

@Tag("Model-tier")
public class AreaTest {

    static final String STRING_FORMAT = 
    "Area{City='%s', State='%s', County='%s', Pickup='%d', Country='%s'}";

    @Test
    public void testCreateArea() {
        // Setup
        String expected_city = "Laundryville";
        String expected_state = "NY";
        String expected_county = "Monroe";
        int expected_pickup = 1;
        String expected_country = "USA";

        // Invoke
        Area area = new Area(expected_city, expected_state, expected_county, expected_pickup, expected_country);

        // Analyze
        assertEquals(expected_city, area.getCity());
        assertEquals(expected_state, area.getState());
        assertEquals(expected_county, area.getCounty());
        assertEquals(expected_pickup, area.getPickup());
        assertEquals(expected_country, area.getCountry());
    }

    
    @Test
    public void testToString() {
        // Setup
        String expected_city = "Laundryville";
        String expected_state = "NY";
        String expected_county = "Monroe";
        int expected_pickup = 1;
        String expected_country = "USA";

        String expected_String = String.format(STRING_FORMAT, expected_city, 
        expected_state, expected_county, expected_pickup, expected_country);

        // Invoke
        Area area = new Area(expected_city, expected_state, expected_county, expected_pickup, expected_country);
        String actual_String = area.toString();

        // Analyze
        assertEquals(expected_String, actual_String);
    }
}
