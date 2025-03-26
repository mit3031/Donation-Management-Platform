package com.ufund.dao;

import com.ufund.dao.NeedDAO;
import com.ufund.models.Need;
import com.ufund.models.Basket;
import com.ufund.dao.BasketDAO;
import com.ufund.dao.UserDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
//import org.springframework.http.ResponseEntity;

import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.doReturn;
// import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BasketDAOTests {

    private BasketDAO basketDAO;
    private UserDAO userDAO;
    private NeedDAO needDAO;

    private final String basketPath = "data/Baskets.txt";
    private final String tempBasketPath = "data/TempBaskets.txt";
    private final String needPath = "data/Needs.txt";
    private final String tempNeedPath = "data/TempNeeds.txt";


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
}