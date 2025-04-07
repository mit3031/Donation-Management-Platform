package com.ufund.dao;

import com.ufund.dao.NeedDAO;
import com.ufund.models.Need;
import com.ufund.models.Basket;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.dao.BasketDAO;
import com.ufund.dao.UserDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.ResponseEntity;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.doReturn;
// import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class BasketDAOTests {

    private BasketDAO basketDAO;
    private UserDAO userDAO;
    private NeedDAO needDAO;

    private final String basketPath = "data/Baskets.txt";
    private final String tempBasketPath = "data/TempBaskets.txt";
    private final String needPath = "data/Needs.txt";
    private final String tempNeedPath = "data/TempNeeds.txt";
    private final String PURCHASE_HISTORY_FILE = "data/Purchases.txt";

    /**
     * Sets up the test environment by initializing the NeedDAO and clearing the Needs.txt file.
     * @throws IOException Throws an exception if the file cannot be created or written to.
     */ 
    @BeforeEach
    void setUp() throws IOException {
        userDAO = mock(UserDAO.class);
        basketDAO = new BasketDAO(userDAO);
        needDAO = new NeedDAO();
        clearFiles();
        clearTempFiles();
        clearPurchaseFile();
    }

        /**
     * Clears the content of the Needs.txt file or creates it if it doesn't exist.
     * @throws IOException Throws an exception if the file cannot be created or written to.
     */
    private void clearFiles() throws IOException {
        File file = new File(basketPath);
        if (file.exists()) {
            new BufferedWriter(new FileWriter(file, false)).close();
        } else {
            file.getParentFile().mkdirs();
            file.createNewFile();
        }
        file = new File(needPath);
        if (file.exists()) {
            new BufferedWriter(new FileWriter(file, false)).close();
        } else {
            file.getParentFile().mkdirs();
            file.createNewFile();
        }

        file = new File(PURCHASE_HISTORY_FILE);
        if (file.exists()) {
            new BufferedWriter(new FileWriter(file, false)).close();
        } else {
            file.getParentFile().mkdirs();
            file.createNewFile();
        }
    }
    
    /**
     * Clears the content of the TempNeeds.txt file or creates it if it doesn't exist.
     */
    private void clearTempFiles() {
        File file = new File(tempBasketPath);
        if (file.exists()) {
            file.delete();
        }
        file = new File(tempNeedPath);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * Specifically clears the purchase history file before each test.
     * This ensures test isolation for purchase recording tests.
     */
    private void clearPurchaseFile() throws IOException {
        File file = new File(PURCHASE_HISTORY_FILE);
        if (file.exists()) {
            new BufferedWriter(new FileWriter(file, false)).close();
        }
    }

    /**
     * Test getBasket: when a need exists, we should return the need
     * @Author Marvynn Talusan
     * @author Aidan Mayes Poduslo
     * @author Maximillian K. Beale
     */ 
    @Test
    void testGetBasket_Found() throws Exception{
       // Setup
       List<Integer> needs = new ArrayList<>();         
       Need need = new Need("test", 10, 5.0, 0, "Essential");
       needDAO.createNeed(need);
       needs.add(need.getNeedID());
       Basket basket = new Basket(needs); 

       // assertions
       assertTrue(basketDAO.addBasket(basket)); 
       assertEquals(basket.getHelperID(), basketDAO.getBasket(basket.getHelperID()).getHelperID());
       assertNotNull(basket);
    }

    // @Test
    // void testAddEmptyBasket() throws Exception{
    //    // Setup
    //    Basket basket = new Basket();          

    //    // assertions
    //    assertTrue(basketDAO.addBasket(basket)); 
    //    assertEquals(1, basketDAO.getBasket(1).getHelperID());
    //    assertNotNull(basket);
    // }

    /**
     * Test getBasket: when a need exists, we should return the need
     * @Author Marvynn Talusan
     * @author Aidan Mayes Poduslo
     * @author Maximillian K. Beale
     */ 
    @Test
    void testGetBasket_NotFound() throws Exception{
        // Analyze
        assertEquals(null, basketDAO.getBasket(1));
    }

    /**
     * Test getAllBaskets: when there is at least one basket, we should return a Basket List
     * @author Maximillian K. Beale
     */
    @Test
    void testGetAllBaskets() throws IOException {
        //Basket set-up
        List<Integer> needs = new ArrayList<>();         
        Need need = new Need("test", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        Basket basket2 = new Basket(needs);
        assertTrue(basketDAO.addBasket(basket));
        assertTrue(basketDAO.addBasket(basket2));

        //Test
        List<Basket> allBaskets = basketDAO.getAllBaskets();
        assertNotNull(allBaskets);
        assertTrue(allBaskets.size()==2);
    }
    /**
     * Tests getBasketNeeds: if a Basket exists, we should be able to pull the Needs from it
     * @author Maximillian K. Beale
     */
    @Test
    void testGetBasketNeeds_Success() throws IOException {
        //Need set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        //Basket set-up
        Basket basket = new Basket(needs);
        assertTrue(basketDAO.addBasket(basket));
        
        List<Need> basketNeeds = basketDAO.getBasketNeeds(basket.getHelperID());
        assertNotNull(needs);
        assertTrue(needs.size()>0);
        assertEquals(10, basketNeeds.get(0).getQuantity());
    }

    @Test
    void testGetBasketNeeds_NoBaskets() throws IOException{
        List<Integer> baskets = basketDAO.getAllHelperIDs();
        for(int helpID : baskets){
            assertTrue(basketDAO.removeBasket(helpID));
        }
        assertTrue(basketDAO.getBasketNeeds(0).isEmpty());
        Basket basket = new Basket(Arrays.asList(1));
        assertTrue(basketDAO.getBasketNeeds(basket.getHelperID()).isEmpty());
    }

    @Test
    void testGetBasketNeeds_InvalidHelperID() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        //Basket set-up
        Basket basket = new Basket(needs);
        assertTrue(basketDAO.addBasket(basket));
        assertFalse(basketDAO.getAllHelperIDs().contains(890));
        assertTrue(basketDAO.getBasketNeeds(890).isEmpty());
    }

    /**
     * Tests addBasket: If we provide a valid HelperID and a List of NeedIDs, then a basket should be created
     * @throws IOException
     */
    @Test
    void testAddBasket_Success() throws IOException {
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket newBasket = new Basket(needs);
        
        assertTrue(basketDAO.addBasket(newBasket));
    }

    /**
     * Tests addBasket: If we provide a valid HelperID and a List of NeedIDs, then a basket should be created
     * @throws IOException
     */
    @Test
    void testAddBasket_NonExistingNeed() throws IOException {
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        // needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket newBasket = new Basket(needs);
        
        assertFalse(basketDAO.addBasket(newBasket));
    }

    @Test
    void testAddBasket_DuplicateNeed() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        needs.add(need.getNeedID());
        Basket newBasket = new Basket(needs);

        assertFalse(basketDAO.addBasket(newBasket));
    }

    @Test
    void testAddBasket_DuplicateBasket() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket newBasket = new Basket(needs);
        assertTrue(basketDAO.addBasket(newBasket));
        assertFalse(basketDAO.addBasket(newBasket));

    }

    /**
     * Tests searchNeeds: If a need exists in a basket, and we search for it,
     * then we should return a list of matching needs.
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchNeeds_Success() throws IOException{
        //Need set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Need need2 = new Need("blue", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need2);
        needs.add(need2.getNeedID());
        //Basket set-up
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //invoke
        List<Need> needsFound = basketDAO.searchNeeds(basket.getHelperID(), "blue");
        
        //assertions
        assertFalse(needsFound.isEmpty());
        assertTrue(needsFound.size()==1);
    }

    /**
     * Tests searchNeeds: If the basket exists but not the need, we should return an empty List
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchNeeds_NoMatch() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //invoke
        List<Need> needsFound = basketDAO.searchNeeds(1, "need");

        //assertions
        assertTrue(needsFound.isEmpty());
    }

    @Test
    void testSearchNeeds_Null() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //invoke

        //assertions
        assertTrue(basketDAO.searchNeeds(basket.getHelperID(), null).size()==1);
    }

    /**
     * Tests searchNeeds: If the basket exists but 
     * we provide an empty search
     * we should get the full basket
     * @throws IOException
     */
    @Test
    void testSearchNeeds_EmptySearch() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        assertTrue(basketDAO.searchNeeds(basket.getHelperID(), "").size()==1);
    }
    
    /**
     * Tests searchNeeds: If no baskets exist, we should return an empty List
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchNeeds_NoBasket() throws IOException{
        List<Need> needsFound = basketDAO.searchNeeds(1, "need");
        assertTrue(needsFound.isEmpty());
    }

    /**
     * Tests searchNeeds: If the given basket does not exist, we should return an empty list
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchNeeds_InvalidBasket() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //invoke
        List<Need> needsFound = basketDAO.searchNeeds(2, "need");

        //assertions
        assertTrue(needsFound.isEmpty());
    }

    /**
     * Tests searchBaskets: if the given basket or baskets exist, we should return a Basket List
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchBaskets_Match() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Need need2 = new Need("George", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need2);
        needs.add(need2.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //invoke
        Basket basketSearch = basketDAO.searchBaskets(basket.getHelperID());

        //assetions
        assertTrue(basketSearch.getHelperID()==basket.getHelperID());
    }

    /**
     * Tests searchBaskets: if the given basket does not exist, we should return null
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchBaskets_NoMatchEmptyBasketList() throws IOException{
        //invoke
        Basket basketSearch = basketDAO.searchBaskets(1);

        //assetions
        assertNull(basketSearch);
    }

    /**
     * Tests searchBaskets: if the given basket does not exist, we should return null
     * @author Maximillian K. Beale
     */
    @Test
    void testSearchBaskets_NoMatch() throws IOException{
        //invoke
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        assertTrue(basketDAO.addBasket(basket));
        assertFalse(basketDAO.getAllHelperIDs().contains(890));
        Basket basketSearch = basketDAO.searchBaskets(890);

        //assetions
        assertNull(basketSearch);
    }

    /**
     * Tests removeBasket: if the given basket exists, we should return true 
     * and delete the basket
     * @author Maximillian K. Beale
     */
    @Test
    void testremoveBasket_Success() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        Basket basket2 = new Basket(needs);
        basketDAO.addBasket(basket2);

        //assertions
        assertTrue(basketDAO.removeBasket(basket.getHelperID()));
        assertTrue(basketDAO.getBasket(basket2.getHelperID()).getHelperID()==basket2.getHelperID());
    }

     /**
     * Tests removeBasket: if the given basket does not exist, we should return false
     * @author Maximillian K. Beale
     */
    @Test
    void testremoveBasket_Failure() throws IOException{
        //set-up
        Basket basket = new Basket(Arrays.asList(1));
        basketDAO.addBasket(basket);
        Basket basket2 = new Basket(Arrays.asList(1));
        basketDAO.addBasket(basket2);

        //assertions
        assertFalse(basketDAO.removeBasket(890));
    }

    /**
     * Tests addNeed: if the basket exists and the need is valid, we should update
     * the basket and return true.
     * @author Maximillian K. Beale
     */
    @Test
    void testAddNeed_Success() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        Need need2 = new Need("Food2", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need2);
        int helpID = basket.getHelperID();
        int needCount = basketDAO.getBasketNeedIDs(helpID).size();

        assertTrue(basketDAO.addBasketNeed(helpID,need2.getNeedID()));
        assertEquals(needCount+1,basketDAO.getBasket(helpID).getNeedIDs().size());
    }

    /**
     * Tests addNeed: if the basket exists and the need is invalid, we should return false.
     * @author Maximillian K. Beale
     */
    @Test
    void testAddNeed_InvalidNeed() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        Need need2 = new Need("Food", 10, 5.0, 0, "Essential");
        int helpID = basket.getHelperID();
        int needCount = basketDAO.getBasketNeedIDs(helpID).size();

        assertFalse(basketDAO.getAllNeedIDs().contains(need2.getNeedID()));
        assertFalse(basketDAO.addBasketNeed(helpID,need2.getNeedID()));
        assertEquals(needCount,basketDAO.getBasketNeedIDs(helpID).size());
    }

    /**
     * Tests addNeed: if the basket is invalid, we should return false.
     * @author Maximillian K. Beale
     */
    @Test
    void testAddNeed_InvalidBasket() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        Need need2 = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need2);
        int helpID = basket.getHelperID();

        assertFalse(basketDAO.getAllHelperIDs().contains(helpID));
        assertFalse(basketDAO.addBasketNeed(helpID,need2.getNeedID()));
    }

     /**
     * Tests removeBasketNeed: if the basket exists and contains the need, we should update
     * the basket and return true.
     * @author Maximillian K. Beale
     */
    @Test
    void testremoveBasketNeed_Success() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        int needCount = basketDAO.getBasketNeedIDs(helpID).size();

        assertTrue(basketDAO.removeBasketNeed(helpID,need.getNeedID()));
        assertEquals(needCount-1,basketDAO.getBasket(helpID).getNeedIDs().size());
    }

    /**
     * Tests removeBasketNeed: if the basket exists but the need is invalid, we should return false.
     * @author Maximillian K. Beale
     */
    @Test
    void testRemoveBasketNeed_InvalidNeed() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        //assertions
        assertFalse(basketDAO.getAllNeedIDs().contains(need.getNeedID()));
        assertFalse(basketDAO.removeBasketNeed(basket.getHelperID(), need.getNeedID()));
    }

    /**
     * Tests removeBasketNeed: if the basket is invalid, we should return false.
     * @author Maximillian K. Beale
     */
    @Test
    void testRemoveBasketNeed_InvalidBasket() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);

        //assertions
        assertFalse(basketDAO.getAllHelperIDs().contains(basket.getHelperID()));
        assertFalse(basketDAO.removeBasketNeed(basket.getHelperID(), need.getNeedID()));
    }

    @Test
    void testRemoveBasket_NeedNotInBasket() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        Need need2 = new Need("Food2", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need2);

        assertFalse(basketDAO.removeBasketNeed(basket.getHelperID(),need2.getNeedID()));
    }

    /**
     * Tests purchaseBasketNeed:
     * @author Maximillian K. Beale
     */
    @Test
    void testPurchaseBasket_LastNeed() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        int needCount = basketDAO.getAllNeedIDs().size()-1;

        assertTrue(basketDAO.purchaseBasket(helpID));
        assertEquals(needCount,basketDAO.getBasket(helpID).getNeedIDs().size());
        assertEquals(needCount,basketDAO.getAllNeedIDs().size());

    }
    
     /**
     * Tests purchaseBasketNeed:
     * @author Maximillian K. Beale
     */
    @Test
    void testPurchaseBasket_Success() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        int needCount = need.getQuantity()-1;

        assertEquals(1,basketDAO.getBasket(helpID).getNeedIDs().size());
        assertTrue(basketDAO.purchaseBasket(helpID));
        assertEquals(0,basketDAO.getBasket(helpID).getNeedIDs().size());
        assertEquals(needCount,basketDAO.getNeed(need.getNeedID()).getQuantity());

    }

     /**
     * Tests purchaseBasketNeed:
     * @author Maximillian K. Beale
     */
    @Test
    void testPurchaseBasket_NonExistingBasket() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        assertFalse(basketDAO.addBasket(basket));
        int helpID = basket.getHelperID();

        assertFalse(basketDAO.purchaseBasket(helpID));
    }

      /**
     * Tests purchaseBasketNeed:
     * @author Maximillian K. Beale
     */
    @Test
    void testPurchaseBasket_NonExistingNeed() throws IOException{
        //set-up
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        List<Integer> needIDs = basketDAO.getAllNeedIDs();

        assertFalse(needIDs.contains(need.getNeedID()-1));
        assertFalse(basketDAO.purchaseBasket(helpID-1));
    }

    @Test
    void testAddBasketNeed_Success() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        int count = basketDAO.getBasketNeedIDs(helpID).size();
        Need need2 = new Need("Food2", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need2);

        assertEquals(1,count);
        assertTrue(basketDAO.addBasketNeed(helpID, need2.getNeedID()));
        assertEquals(2,basketDAO.getBasketNeedIDs(helpID).size());
    }

    @Test
    void testAddBasketNeed_InvalidNeed() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        int helpID = basket.getHelperID();
        int count = basketDAO.getBasketNeedIDs(helpID).size();
        Need need2 = new Need("Food2", 1, 5.0, 0, "Essential");

        assertEquals(1,count);
        assertFalse(basketDAO.addBasketNeed(helpID, need2.getNeedID()));
    }

    @Test
    void testAddBasketNeed_InvalidBasket() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        int helpID = basket.getHelperID();
        Need need2 = new Need("Food2", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need2);

        assertFalse(basketDAO.addBasketNeed(helpID, need2.getNeedID()));
    }


    @Test
    void testRemoveNeed_Success() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));

        assertTrue(basketDAO.removeNeed(need));
        assertNull(needDAO.getNeed("Water"));
    }

    @Test
    void testRemoveNeed_Failure() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");

        assertNull(needDAO.getNeed("Water"));
        assertFalse(basketDAO.removeNeed(need));
    }

    @Test
    void testCreateNeed_Success() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(basketDAO.createNeed(need));
        assertEquals("Water",basketDAO.getNeed(need.getNeedID()).getName());
    }

    @Test
    void testCreateNeed_Failure() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(basketDAO.createNeed(need));
        assertFalse(basketDAO.createNeed(need));
    }

    @Test
    void testUpdatePurchaseNeed_Success() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(basketDAO.createNeed(need));
        assertTrue(basketDAO.updatePurchaseNeed(need));
        assertEquals(4,basketDAO.getNeed(need.getNeedID()).getQuantity());
    }

    @Test
    void testUpdatePurchaseNeed_Failure() throws IOException{
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertFalse(basketDAO.updatePurchaseNeed(need));
    }

    @Test
    void testGetBasketCount() throws IOException{
        assertEquals(basketDAO.getAllHelperIDs().size(),basketDAO.getBasketCount());
    }

    @Test
    void testGetBasket_Success() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        Basket basket2 = basketDAO.getBasket(basket.getHelperID());

        assertEquals(basket.getHelperID(),basket2.getHelperID());
        assertEquals(basket.getNeedIDs(),basket.getNeedIDs());
    }

    @Test
    void testGetBasket_InvalidHelperID() throws IOException{
        List<Integer> needs = new ArrayList<>();
        Need need = new Need("Food", 1, 5.0, 0, "Essential");
        needDAO.createNeed(need);
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);

        assertFalse(basketDAO.getAllHelperIDs().contains(890));
        assertNull(basketDAO.getBasket(890));
    }

    // Below is the Unit Test for Purchase Basket And Purchase History that we use

    /**
     * Test that purchaseBasketN returns "NO_BASKET" when helper has no basket.
     * @Author Marvynn Talusasn
     */
    @Test
    void testPurchaseBasketN_NoBasket() throws IOException {
        String result = basketDAO.purchaseBasketN(1, 101, 1);
        assertEquals("NO_BASKET", result);
    }

    /**
     * Test that purchaseBasketN returns "EMPTY" when basket exists but contains no needs.
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_EmptyBasket() throws IOException {
        // Setup empty basket
        Basket basket = new Basket(new ArrayList<>());
        basketDAO.addBasket(basket);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), 101, 1);
        assertEquals("EMPTY", result);
    }

    /**
     * Test that purchaseBasketN returns "NEED_NOT_FOUND" when requested need ID isn't in basket.
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_NeedNotFound() throws IOException {
        // Setup two different needs
        Need needInBasket = new Need("InBasket", 5, 10.0, 0, "Essential");
        Need needToPurchase = new Need("ToPurchase", 5, 10.0, 0, "Essential");
        needDAO.createNeed(needInBasket);
        needDAO.createNeed(needToPurchase);
        
        // Setup basket with only one need
        List<Integer> needs = new ArrayList<>();
        needs.add(needInBasket.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), 
            needToPurchase.getNeedID(), 1);
        assertEquals("NEED_NOT_FOUND", result);
    }

    /**
     * Test that purchaseBasketN returns "INVALID_QUANTITY" when requested quantity exceeds available.
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_InvalidQuantity() throws IOException {
        // Setup test need and basket
        Need need = new Need("Food", 5, 10.0, 0, "Essential");
        needDAO.createNeed(need);
        
        List<Integer> needs = new ArrayList<>();
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), need.getNeedID(), 6);
        assertEquals("INVALID_QUANTITY", result);
    }

    /**
     * Test that purchaseBasketN returns "INSUFFICIENT_BALANCE" when user lacks funds.
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_InsufficientBalance() throws IOException {
        // Setup test need and basket
        Need need = new Need("Food", 5, 10.0, 0, "Essential");
        needDAO.createNeed(need);
        
        List<Integer> needs = new ArrayList<>();
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        // Mock insufficient balance
        when(userDAO.getBalance(basket.getHelperID())).thenReturn(15.0);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), need.getNeedID(), 2);
        assertEquals("INSUFFICIENT_BALANCE", result);
    }

    /**
     * Test that purchaseBasketN returns "SUCCESS" and properly updates quantity for regular needs with a status of 0
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_Success_RegularNeed() throws IOException {
        // Setup test need and basket
        Need need = new Need("Food", 5, 10.0, 0, "Essential");
        needDAO.createNeed(need);
        
        List<Integer> needs = new ArrayList<>();
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        // Mock sufficient balance
        when(userDAO.getBalance(basket.getHelperID())).thenReturn(100.0);
        when(userDAO.deductBalance(basket.getHelperID(), 20.0)).thenReturn(true);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), need.getNeedID(), 2);
        assertEquals("SUCCESS", result);
        
        // Verify need was updated
        Need updatedNeed = needDAO.getNeedfromID(need.getNeedID());
        assertEquals(3, updatedNeed.getQuantity());
    }

    /**
     * Test that purchaseBasketN returns "SUCCESS" without changing quantity for special needs (status=1).
     * @Author Marvynn Talusan
     */

    @Test
    void testPurchaseBasketN_Success_SpecialNeed() throws IOException {
        // Setup test need (status=1) and basket
        Need need = new Need("Medicine", 5, 10.0, 1, "Special");
        needDAO.createNeed(need);
        
        List<Integer> needs = new ArrayList<>();
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        //sufficient balance
        when(userDAO.getBalance(basket.getHelperID())).thenReturn(100.0);
        when(userDAO.deductBalance(basket.getHelperID(), 20.0)).thenReturn(true);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), need.getNeedID(), 2);
        assertEquals("SUCCESS", result);
        
        // Verify need quantity wasn't changed (special need)
        Need updatedNeed = needDAO.getNeedfromID(need.getNeedID());
        assertEquals(5, updatedNeed.getQuantity());
    }

    /**
     * Test that purchaseBasketN returns "SUCCESS" and removes need when quantity reaches zero.
     * @Author Marvynn Talusan
     */
    @Test
    void testPurchaseBasketN_Success_FullyFulfilled() throws IOException {
        // Setup test need and basket
        Need need = new Need("Food", 2, 10.0, 0, "Essential");
        needDAO.createNeed(need);
        
        List<Integer> needs = new ArrayList<>();
        needs.add(need.getNeedID());
        Basket basket = new Basket(needs);
        basketDAO.addBasket(basket);
        
        // sufficient balance
        when(userDAO.getBalance(basket.getHelperID())).thenReturn(100.0);
        when(userDAO.deductBalance(basket.getHelperID(), 20.0)).thenReturn(true);
        
        String result = basketDAO.purchaseBasketN(basket.getHelperID(), need.getNeedID(), 2);
        assertEquals("SUCCESS", result);
        
        // Verify need was removed
        assertNull(needDAO.getNeedfromID(need.getNeedID()));
        
        // Verify basket need was removed
        assertFalse(basketDAO.getBasketNeedIDs(basket.getHelperID()).contains(need.getNeedID()));
    }

    /**
     * Test that recordPurchaseTransaction successfully writes a purchase record to file.
     * @Author Marvynn Talusan
     */
    @Test
    void testRecordPurchaseTransaction_Success() throws IOException {
    
        int userId = 1;
        int needId = 101;
        int quantity = 2;
        double total = 29.99;
        int status = 0;
        String needName = "Notebook";

  
        basketDAO.recordPurchaseTransaction(userId, needId, quantity, total, status, needName);

        List<String> lines = Files.readAllLines(Paths.get(PURCHASE_HISTORY_FILE));
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).contains("\"userId\":" + userId));
        assertTrue(lines.get(0).contains("\"needName\":\"" + needName + "\""));
    }

    /**
     * Test that recordPurchaseTransaction appends to existing file without overwriting.
     * @Author Marvynn Talusan
     */
    @Test
    void testRecordPurchaseTransaction_AppendsToFile() throws IOException {
        
        new FileWriter(PURCHASE_HISTORY_FILE, false).close();
    
        // 1. Write initial record WITH newline
        String initialRecord = "{\"userId\":1,\"needId\":100,\"quantity\":1,\"total\":10.0}\n";
        Files.write(Paths.get(PURCHASE_HISTORY_FILE), 
                initialRecord.getBytes(),
                StandardOpenOption.CREATE);
        
        // 2. Add new record
        basketDAO.recordPurchaseTransaction(2, 101, 3, 45.0, 1, "Textbook");
        
        List<String> lines = Files.readAllLines(Paths.get(PURCHASE_HISTORY_FILE));
        assertEquals(2, lines.size(), 
            "Should have 2 records - actual lines: " + lines);
        assertTrue(lines.get(0).contains("\"userId\":1"), 
            "First record should contain initial data");
        assertTrue(lines.get(1).contains("\"userId\":2"), 
            "Second record should contain new data");
    }

    /**
     * Test that recordPurchaseTransaction handles all required fields correctly.
     * @Author Marvynn Talusan
     */
    @Test
    void testRecordPurchaseTransaction_AllFieldsPresent() throws IOException {

        basketDAO.recordPurchaseTransaction(1, 101, 2, 20.0, 0, "Pencil");

        String record = Files.readString(Paths.get(PURCHASE_HISTORY_FILE));
        assertTrue(record.contains("\"userId\":1"));
        assertTrue(record.contains("\"needId\":101"));
        assertTrue(record.contains("\"quantity\":2"));
        assertTrue(record.contains("\"total\":20.0"));
        assertTrue(record.contains("\"status\":0"));
        assertTrue(record.contains("\"needName\":\"Pencil\""));
        assertTrue(record.contains("\"timestamp\""));
    }

    /**
     * Test that recordPurchaseTransaction creates file if it doesn't exist.
     * @Author Marvynn Talusan
     */
    @Test
    void testRecordPurchaseTransaction_CreatesFile() {
        //Ensure file dosen't exist
        new File(PURCHASE_HISTORY_FILE).delete();

        basketDAO.recordPurchaseTransaction(1, 101, 1, 10.0, 0, "Eraser");

        // Verify
        assertTrue(Files.exists(Paths.get(PURCHASE_HISTORY_FILE)));
    }

    /**
     * Test that formatTimestamp correctly converts ISO timestamp to readable format.
     * @Author Marvynn Talusan
    
    @Test
    void testFormatTimestamp() {
        String isoTime = "2023-12-15T14:30:45.123";
        String formatted = basketDAO.formatTimestamp(isoTime);
        assertTrue(formatted.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2} (AM|PM)"));
    }
         */

    /**
     * Test that formatPurchaseEntry creates correct message for regular purchases.
     * @Autho Marvynn Talusan
     */
    @Test
    void testFormatPurchaseEntry_Regular() throws Exception {
        Map<String, Object> record = new HashMap<>();
        record.put("quantity", 2);
        record.put("needName", "Notebook");
        record.put("total", 29.99);
        record.put("timestamp", "2023-12-15T14:30:45.123");
        record.put("status", 0);
        
        String result = basketDAO.formatPurchaseEntry(record);
        assertTrue(result.contains("You bought 2 quantities of Notebook for $29.99"));
        assertFalse(result.contains("fulfilled"));
    }

    /**
     * Test that formatPurchaseEntry adds fulfillment text for status=1 purchases.
     * @Author Marvynn Talusan
     */
    @Test
    void testFormatPurchaseEntry_Fulfilled() throws Exception {
        Map<String, Object> record = new HashMap<>();
        record.put("quantity", 1);
        record.put("needName", "Textbook");
        record.put("total", 45.00);
        record.put("timestamp", "2023-12-15T14:30:45.123");
        record.put("status", 1);
        
        String result = basketDAO.formatPurchaseEntry(record);
        assertTrue(result.contains("You have fulfilled Textbook"));
    }

    /**
     * Test that getUserPurchaseHistory returns empty list when no purchases exist.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_NoPurchases() throws IOException {
    
        new FileWriter(PURCHASE_HISTORY_FILE, false).close();
        
        List<String> history = basketDAO.getUserPurchaseHistory(1);
        assertTrue(history.isEmpty());
    }

    /**
     * Test that getUserPurchaseHistory correctly filters by user ID.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_FiltersByUser() throws IOException {

        String purchase1 = "{\"userId\":1,\"needId\":101,\"quantity\":2,\"total\":20.0,\"status\":0,\"needName\":\"Pencil\",\"timestamp\":\"2023-12-15T14:30:45.123\"}";
        String purchase2 = "{\"userId\":2,\"needId\":102,\"quantity\":1,\"total\":15.0,\"status\":1,\"needName\":\"Notebook\",\"timestamp\":\"2023-12-15T14:35:00.000\"}";
        
        Files.write(Paths.get(PURCHASE_HISTORY_FILE), 
                (purchase1 + "\n" + purchase2).getBytes(),
                StandardOpenOption.CREATE);
        
        List<String> user1History = basketDAO.getUserPurchaseHistory(1);
        assertEquals(1, user1History.size());
        assertTrue(user1History.get(0).contains("Pencil"));
        
        List<String> user2History = basketDAO.getUserPurchaseHistory(2);
        assertEquals(1, user2History.size());
        assertTrue(user2History.get(0).contains("Notebook"));
    }

    /**
     * Test that getUserPurchaseHistory returns multiple entries in order.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_MultipleEntries() throws IOException {
       // Setup with complete purchase records
        String purchase1 = "{\"userId\":1,\"needId\":101,\"quantity\":1,\"total\":10.0,\"status\":0,\"needName\":\"First\",\"timestamp\":\"2023-12-15T14:30:00.000\"}";
        String purchase2 = "{\"userId\":1,\"needId\":102,\"quantity\":2,\"total\":20.0,\"status\":0,\"needName\":\"Second\",\"timestamp\":\"2023-12-15T14:35:00.000\"}";
        
        Files.write(Paths.get(PURCHASE_HISTORY_FILE), 
                (purchase1 + "\n" + purchase2).getBytes(),
                StandardOpenOption.CREATE);
        
        List<String> history = basketDAO.getUserPurchaseHistory(1);
        assertEquals(2, history.size(), 
            "Should return 2 purchases. Actual: " + history.size());
        assertTrue(history.get(0).contains("First"), 
            "First purchase should be first in list");
        assertTrue(history.get(1).contains("Second"), 
            "Second purchase should be second in list");
        }
}