package com.ufund.api.ufundapi;

import com.ufund.DAOs.NeedDAO;
import com.ufund.Models.Need;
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
    private final String filePath = "ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt";
    private final String tempFilePath = "ufund-api/src/main/java/com/ufund/Models/FileStorage/TempNeeds.txt";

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
     * Test the getAllNeeds returns, when a need exists
     * @Author Marvynn Talusan
     */ 

     @Test
     void testGetALLNeeds_Found() throws Exception{
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        doReturn(needs).when(needDAO).getAllNeeds();
        Need need = needDAO.getNeed("Food");

        assertEquals("Food", need.getName());
        assertNotNull(need);
     }

     /**
     * Test the getAllNeeds returns, when a need does not exist
     * @Author Marvynn Talusan
     */ 

     @Test
     void testGetALLNeeds_Not_Found() throws Exception{
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        doReturn(needs).when(needDAO).getAllNeeds();
        Need need = needDAO.getNeed("WaterIsNotWet");

        assertNull(need);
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
     * Test that searchNeeds returns matching needs when they exist.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testSearchNeeds_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        
        assertTrue(needDAO.createNeed(need1));
        assertTrue(needDAO.createNeed(need2));

        List<Need> result = needDAO.searchNeeds("Food");

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Food")));
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Food Supplies")));
    }

    /**
     * Test that searchNeeds returns an empty list when no matches are found.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testSearchNeeds_NoMatch() throws Exception {
        Need need1 = new Need("Water", 5, 2.0, 0, "Essential");
        needDAO.createNeed(need1);

        List<Need> result = needDAO.searchNeeds("Food");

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
        List<Need> remaining = needDAO.getAllNeeds();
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
        List<Need> allNeeds = needDAO.getAllNeeds();
        assertTrue(allNeeds.isEmpty());

        // Try to delete a need that does not exist.
        assertFalse(needDAO.deleteNeed("NonExistent"));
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

        List<Need> allNeeds = needDAO.getAllNeeds();

        assertEquals(2, allNeeds.size());
    }
    
    /**
     * Test that updateNeed successfully updates a need.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     */
    @Test
    void testUpdateNeed_Success() throws Exception {
        Need need = new Need("Five", 3, 6.0, 0, "Essential");
        assertTrue(needDAO.createNeed(need));
        Need testNeed = new Need("Five",2,7.0,0,"Essential");
        assertTrue(needDAO.updateNeed(testNeed));
    }

      /**
     * Tests updateNeed returns with a requested need does not exist.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     */
    @Test
    void testUpdateNeed_NotFound() throws Exception {
        List<Need> allNeeds = needDAO.getAllNeeds();
        assertTrue(allNeeds.isEmpty());
        Need testNeed = new Need("Apple",2,7.0,0,"Essential");
        assertFalse(needDAO.updateNeed(testNeed));
    }
}
