package com.ufund.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.models.*;

import java.util.*;

/**
 * JUnit test for the Cupboard model.
 * 
 * @author Aidan Mayes Poduslo
 */

@Tag("Model-tier")
public class CupboardTest {
    

    static final String STRING_FORMAT = 
        "Cupboard{needs=%s, Name='%s', receivers=%s}";

    @Test
    public void testCreateCupboard() {
        // Setup
        String expected_name = "Cup!";
        
        List<Need> testNeedsList = new ArrayList<Need>();
        Need a = new Need("Pizza", 20, 4.99, 0, "Object");
        Need b = new Need("Hot Dog", 1, 0.99, 1, "Object");
        Need c = new Need("Internet", 1, 30.00, 0, "Service");
        testNeedsList.add(a);
        testNeedsList.add(b);
        testNeedsList.add(c);
        List<Receiver> testReceiversList = new ArrayList<Receiver>();
        Receiver d = new Receiver("a", "b", "c", null);
        Receiver e = new Receiver("b", "b", "b", null);
        testReceiversList.add(d);
        testReceiversList.add(e);

        // Invoke
        Cupboard cupboard = new Cupboard(expected_name, testNeedsList, testReceiversList);

        // Analyze
        assertEquals(expected_name, cupboard.getName());
        assertEquals(testNeedsList, cupboard.getNeeds());
        assertEquals(testReceiversList, cupboard.getReceivers());
    }

    
    @Test
    public void testCreateCupboard_empty() {
        // Setup

        // Invoke
        Cupboard cupboard = new Cupboard(null, null, null);

        // Analyze
        assertEquals(null, cupboard.getName());
        assertEquals(null, cupboard.getNeeds());
    }

    
    @Test
    public void testToString() {
        // Setup
        String expected_name = "apple!";

        List<Need> testNeedsList = new ArrayList<Need>();
        Need a = new Need("Pizza", 20, 4.99, 0, "Object");
        Need b = new Need("Hot Dog", 1, 0.99, 1, "Object");
        Need c = new Need("Internet", 1, 30.00, 0, "Service");
        testNeedsList.add(a);
        testNeedsList.add(b);
        testNeedsList.add(c);

        List<Receiver> testReceiversList = new ArrayList<Receiver>();

        String expected_string = String.format(STRING_FORMAT, 
        testNeedsList, expected_name, testReceiversList );

        // Invoke
        Cupboard cupboard = new Cupboard(expected_name, testNeedsList, testReceiversList);

        String actual_string = cupboard.toString();

        // Analyze
        assertEquals(expected_string, actual_string);
    }
}
