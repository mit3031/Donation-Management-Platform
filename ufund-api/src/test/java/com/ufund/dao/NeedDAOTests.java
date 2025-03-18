package com.ufund.dao;

import com.ufund.dao.NeedDAO;
import com.ufund.models.Need;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

public class NeedDAOTests {

    private NeedDAO needDAO;
    private final String filePath = "data/Needs.txt";
    private final String tempFilePath = "data/TempNeeds.txt";

    /**
     * Sets up the test environment by initializing the NeedDAO and clearing the Needs.txt file.
     * @throws IOException Throws an exception if the file cannot be created or written to.
     */ 
    @BeforeEach
    void setUp() throws IOException {
        needDAO = new NeedDAO();
        clearNeedsFile();
        clearTempNeedsFile();
    }

/**
     * Test getNeeds: when a need exists, we should return the need
     * @Author Marvynn Talusan
     * @author Aidan Mayes Poduslo
     */ 
     @Test
     void testGetNeed_Found() throws Exception{
        // Setup
        Need need = new Need("Food", 10, 5.0, 0, "Essential");
        
        // Invoke
        assertTrue(needDAO.createNeed(need));           

        // Analyze
        assertEquals("Food", needDAO.getNeed("Food").getName());
        assertNotNull(need);
     }

     /**
     * Test the getNeed returns, when the need does not exist
     * @Author Marvynn Talusan
     * @author Aidan Mayes Poduslo
     */ 
     @Test
     void testGetNeed_Not_Found() throws Exception{
        // Setup
        
        // Invoke          

        // Analyze
        assertEquals(null, needDAO.getNeed("Food"));
     }

    /**
     * Clears the content of the Needs.txt file or creates it if it doesn't exist.
     * @throws IOException Throws an exception if the file cannot be created or written to.
     */
    private void clearNeedsFile() throws IOException {
        File file = new File(filePath);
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
    private void clearTempNeedsFile() {
        File file = new File(tempFilePath);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * Test that GetNeeds returns matching needs when they exist.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testGetNeeds_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        
        assertTrue(needDAO.createNeed(need1));
        assertTrue(needDAO.createNeed(need2));

        List<Need> result = needDAO.getNeeds("Food");

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Food")));
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Food Supplies")));
    }

    /**
     * Test that GetNeeds returns an empty list when no matches are found.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testGetNeeds_NoMatch() throws Exception {
        Need need1 = new Need("Water", 5, 2.0, 0, "Essential");
        needDAO.createNeed(need1);

        List<Need> result = needDAO.getNeeds("Food");

        assertTrue(result.isEmpty());
    }

    /**
     * Test that deleteNeed successfully deletes a need when it exists.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_Success() throws Exception {
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));

        assertTrue(needDAO.deleteNeed("Water"));
        assertNull(needDAO.getNeed("Water"));
    }

    /**
     * Test that deleteNeed successfully deletes a need when multiple needs exist, and make sure the others remain afterwards.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_MultipleNeeds() throws Exception {
        Need need1 = new Need("Water", 5, 2.0, 0, "Essential");
        Need need2 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need3 = new Need("Shelter", 1, 100.0, 0, "Essential");

        assertTrue(needDAO.createNeed(need1));
        assertTrue(needDAO.createNeed(need2));
        assertTrue(needDAO.createNeed(need3));

        // Delete "Food" need.
        assertTrue(needDAO.deleteNeed("Food"));

        // Check that "Food" is removed but the other needs remain.
        List<Need> remaining = needDAO.getNeeds("");
        assertFalse(remaining.stream().anyMatch(n -> n.getName().equals("Food")));
        assertTrue(remaining.stream().anyMatch(n -> n.getName().equals("Water")));
        assertTrue(remaining.stream().anyMatch(n -> n.getName().equals("Shelter")));
    }

    /**
     * Test that deleteNeed returns false when the need does not exist.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_NotFound() throws Exception {
        // Ensure file is empty.
        List<Need> allNeeds = needDAO.getNeeds("");
        assertTrue(allNeeds.isEmpty());

        // Try to delete a need that does not exist.
        assertFalse(needDAO.deleteNeed("NonExistent"));
    }
    
    /**
     * testDeleteNeedwithID_Success tests deleting a need by using
     * its id instead of its name. Here is a positive case where the
     * deletion should work as the need exists.
     * @throws Exception An exception is thrown if the deletion fails
     * @author Aidan Mayes Poduslo
     */
    @Test
    void testDeleteNeedwithID_Success() throws Exception {
        // Setup
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));

        // Invoke
        assertTrue(needDAO.deleteNeedwithID(need.getNeedID()));

        // Analyze
        assertNull(needDAO.getNeed("Water"));
    }

    /**
     * testDeleteNeedwithID_NotFound tests deleting a need by using
     * its id instead of its name. Here is a failure case where the
     * deletion shouldn't work as id specified doesn't exist.
     * @throws Exception An exception is thrown if the deletion fails
     * @author Aidan Mayes Poduslo
     */
    @Test
    void testDeleteNeedwithID_NotFound() throws Exception {
        // Setup
        Need need = new Need("Water", 5, 2.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));
        int wrongid = need.getNeedID()+1;

        // Invoke and Analyze
        assertFalse(needDAO.deleteNeedwithID(wrongid)); 
    }

    /**
     * Test that the createNeeds function works
     * @throws Exception Throws an exception if the creation fails.
     * @Author Gurshaan Bassi
    */
    @Test
    void testCreateNeed() throws Exception {
        Need need = new Need("Water", 5, 2.0, 0, "Essential");

        assertTrue(needDAO.createNeed(need));

        Need retrievedNeed = needDAO.getNeed("Water");
      
        assertEquals("Water", retrievedNeed.getName());
    }

    /**
     * Test that the getAllNeeds function works
     * @throws Exception Throws an exception if the fetching fails.
     * @Author Gurshaan Bassi
    */
    @Test
    void testGetAllNeeds() throws Exception {
        needDAO.createNeed(new Need("Water", 5, 2.0, 0, "Essential"));
        needDAO.createNeed(new Need("Food", 10, 5.0, 0, "Essential"));

        List<Need> allNeeds = needDAO.getNeeds("");

        assertEquals(2, allNeeds.size());
    }
    
    /**
     * Test that updateNeed successfully updates a need.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     */
    @Test
    void testUpdateNeedName_Success() throws Exception {
        Need need = new Need("Five", 3, 6.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));

        Need testNeed = new Need("Six",2,7.0,0,"Garbage!");

        // since our constructor adds an id automatically we need to manually set the id to match
        testNeed.setNeedID(need.getNeedID());

        assertTrue(needDAO.updateNeed(testNeed));
    }

      /**
     * Tests updateNeed returns with a requested need does not exist.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     */
    @Test
    void testUpdateNeed_NotFound() throws Exception {
        List<Need> allNeeds = needDAO.getNeeds("");
        assertTrue(allNeeds.isEmpty());
        Need testNeed = new Need("Apple",2,7.0,0,"Essential");
        assertFalse(needDAO.updateNeed(testNeed));
    }
}
