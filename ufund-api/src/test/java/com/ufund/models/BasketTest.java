package com.ufund.models;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import com.ufund.models.*;

/**
 * JUnit tests for the Basket model.
 */

 @Tag("Model-tier")
public class BasketTest{
    static final String STRING_FORMAT = "Basket{HelperID='%s',NeedIDs='%d'}";

    @Test
    public void testCreateBasket(){
        //set-up
        int helperID = 1;
        String needID1 = "one";
        String needID2 = "two";
        String needID3 = "three";
        List<String> needs = new ArrayList<String>();

        //test
        Basket basket = new Basket(helperID,needs);
        //analyse
        assertEquals(helperID, basket.getHelperID());
        assertEquals(needs, basket.getNeedIDs());
    }
}
