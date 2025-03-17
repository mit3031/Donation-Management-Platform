package com.ufund.models;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

/**
 * JUnit tests for the Basket model.
 */

 @Tag("Model-tier")
public class BasketTest{
    static final String STRING_FORMAT = "Basket{helperID=%d, needIDs=%s}";

    /**
     * Testing that a valid basket is created.
     * @author Maximillian K. Beale
     */
    @Test
    public void testCreateBasket(){
        //set-up
        int needID1 = 1;
        List<Integer> needs = new ArrayList<>();
        needs.add(needID1);

        //test
        Basket basket = new Basket(needs);
        Basket basket2 = new Basket(needs);
        //analyse
        assertTrue(basket.getHelperID()>0);
        assertEquals(needs, basket.getNeedIDs());
        assertTrue(basket2.getHelperID()>0);
    }

    /**
     * Tests setNeedIDs: Upon receiving a Integer List of Need IDs,
     * replace the old Need ID list.
     */
    @Test
    public void testSetNeedIDs(){
        //set-up
        int needID1 = 1;
        int needID2 = 2;
        List<Integer> needs = new ArrayList<>();
        needs.add(needID1);
        Basket basket = new Basket(needs);

        //invoke
        needs.add(needID2);
        basket.setNeedIDs(needs);

        //assertions
        assertTrue(basket.getNeedIDs().size()==2);
    }

    @Test
    public void testToString(){
        int need = 1;
        List<Integer> needs = new ArrayList<>();
        needs.add(need);
        Basket basket = new Basket(needs);
        int helpID = basket.getHelperID();

        String expected = String.format(STRING_FORMAT, helpID, needs.toString());
        String actual = basket.toString();

        assertEquals(expected, actual);
    }
}
