package com.ufund.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.ufund.Models.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.*;

/**
 * JUnit test for the Cupboard model.
 * 
 * @author Aidan Mayes Poduslo
 */

@Tag("Model-tier")
public class CupboardTests {
    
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

        // Invoke
        Cupboard cupboard = new Cupboard("Cup!", testNeedsList, null);

        // Analyze
        assertEquals(expected_name, cupboard.getName());
        assertEquals(testNeedsList, cupboard.getNeeds());
    }
}
