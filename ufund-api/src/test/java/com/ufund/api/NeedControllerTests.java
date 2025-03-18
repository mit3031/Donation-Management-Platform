package com.ufund.api;

import com.ufund.api.NeedController;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.ufund.dao.NeedDAO;
import com.ufund.models.Need;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NeedControllerTests {

    @Mock
    private NeedDAO needDAO;

    @InjectMocks
    private NeedController needController;

    @BeforeEach
    void setUp() {
    }

    /**
    * Test the getNeed returns when a need existss
     * @Author Marvynn Talusan
     */ 

     @Test
     void testGetNeed_Found() throws Exception{
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        when(needDAO.getNeed("Food")).thenReturn(need1);

        ResponseEntity<Need> response = needController.getNeed("Food");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need1, response.getBody());
     }

     /**
     * Test the getNeed returns when it dosen't exist
     * @Author Marvynn Talusan
     */ 

     @Test
     void testGetNeed_Not_Found() throws Exception{
        when(needDAO.getNeed("Nothing")).thenReturn(null);

        ResponseEntity<Need> response = needController.getNeed("Nothing");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
     }

     /**
    * Test the getNeed handles JsonProcessingException
    * @Author Marvynn Talusan
    */
    @Test
    void testGetNeed_JsonProcessingException() throws Exception {
        when(needDAO.getNeed("Food")).thenThrow(JsonProcessingException.class);

        ResponseEntity<Need> response = needController.getNeed("Food");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    /**
    * Test the getNeed handles FileNotFoundException
    * @Author Marvynn Talusan
    */
    @Test
    void testGetNeed_FileNotFoundException() throws Exception {
        when(needDAO.getNeed("Food")).thenThrow(FileNotFoundException.class);

        ResponseEntity<Need> response = needController.getNeed("Food");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    /**
     * Test that getNeeds returns an array of needs
     * when needs are present
     * @Author Marvynn Talusan
     * @author Aidan Mayes Poduslo
     */ 

     @Test
     void testgetNeeds_Found() throws Exception{
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        when(needDAO.getNeeds("")).thenReturn(needs);

        ResponseEntity<List<Need>> response = needController.getNeeds("");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());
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
        List<Need> needs = Arrays.asList(need1, need2);

        when(needDAO.getNeeds("Food")).thenReturn(needs);

        ResponseEntity<List<Need>> response = needController.getNeeds("Food");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(needDAO, times(1)).getNeeds("Food");
    }

    /**
     * Test that GetNeeds returns an empty list when no matches are found.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testGetNeeds_NoResults() throws Exception {
        when(needDAO.getNeeds("NonExisting")).thenReturn(Collections.emptyList());

        ResponseEntity<List<Need>> response = needController.getNeeds("NonExisting");
        
        // TODO: DO WE WANT A DIFFERENT STATUS CODE IF NO MATCHES FOUND?
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(needDAO, times(1)).getNeeds("NonExisting");
    }

    /**
     * Test that GetNeeds returns an error when an exception occurs.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testGetNeeds_Exception() throws Exception {
        when(needDAO.getNeeds("Error"))
                .thenThrow(new JsonProcessingException("Test exception") {});

        ResponseEntity<List<Need>> response = needController.getNeeds("Error");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(needDAO, times(1)).getNeeds("Error");
    }

    // Test successful deletion of a need.
    /**
     * Test that deleteNeed successfully deletes a need when it exists.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_Success() throws Exception {
        when(needDAO.deleteNeed("Food")).thenReturn(true);

        ResponseEntity<Need> response = needController.deleteNeed("Food");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(needDAO, times(1)).deleteNeed("Food");
    }

    /**
     * Test that deleteNeed returns NOT_FOUND when the need does not exist.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_NotFound() throws Exception {
        when(needDAO.deleteNeed("Food")).thenReturn(false);

        ResponseEntity<Need> response = needController.deleteNeed("Food");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(needDAO, times(1)).deleteNeed("Food");
    }

    /**
     * Test that deleteNeed returns an error when an exception occurs.
     * @throws Exception Throws an exception if the deletion fails.
     * @Author Spencer Griebel
     */
    @Test
    void testDeleteNeed_Exception() throws Exception {
        when(needDAO.deleteNeed("Error")).thenThrow(new IOException("Test IO Exception"));

        ResponseEntity<Need> response = needController.deleteNeed("Error");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(needDAO, times(1)).deleteNeed("Error");
    }

    /**
     * Test the createNeed function
     * @throws Exception Throws an exception if the creation fails.
     * @Author Gurshaan Bassi
     */
    @Test
    @SuppressWarnings("deprecation")
    void testCreateNeed() throws Exception {
        Need need = new Need("Water", 5, 2.0, 0, "Essential");

        when(needDAO.createNeed(need)).thenReturn(true);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(200, response.getStatusCodeValue());
        verify(needDAO, times(1)).createNeed(need);
    }

    /**
    * Test the createNeed returns BAD_REQUEST when invalid data is provided
    * @Author Marvynn Talusan
    */
    @Test
    void testCreateNeed_Invalid() throws Exception {
        Need invalidNeed = new Need("", 0, 0.0, 0, ""); // Invalid need with empty fields

        ResponseEntity<Need> response = needController.createNeed(invalidNeed);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    /**
    * Test the createNeed returns custom 419 status when creation fails
    * @Author Marvynn Talusan
    */
    @Test
    void testCreateNeed_Failure() throws Exception {
        Need need = new Need("Food", 10, 5.0, 0, "Essential");

        when(needDAO.createNeed(need)).thenReturn(false);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(HttpStatus.valueOf(419), response.getStatusCode());
    }

    /**
    * Test the createNeed handles IOException and returns INTERNAL_SERVER_ERROR
    * @Author Marvynn Talusan
    */
    @Test
    void testCreateNeed_IOException() throws Exception {
        Need need = new Need("Food", 10, 5.0, 0, "Essential");

        when(needDAO.createNeed(need)).thenThrow(IOException.class);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }


     /**
     * Test that updateNeed successfully updates a need.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     * @author Aidan Mayes Poduslo
     */
    @Test
    void testUpdateNeed_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        
        when(needDAO.updateNeed(need1)).thenReturn(true);

        ResponseEntity<Need> response = needController.updateNeed(need1);
       
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(needDAO, times(1)).updateNeed(need1);
    }

    /**
     * Test that updateNeed returns 'not found' when the requested need does not exist.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     * @author Aidan Mayes Poduslo
     */
    @Test
    void testUpdateNeed_NotFound() throws Exception {
        Need newNeed = new Need("Vermillion", 10, 5.0, 0, "Essential");
        when(needDAO.updateNeed(newNeed)).thenReturn(false);
        ResponseEntity<Need> response = needController.updateNeed(newNeed);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(needDAO, times(1)).updateNeed(newNeed);
    }

    /**
     * Test that updateNeed throws an exception if there is an error.
     * @throws Exception Throws exception if the update fails.
     * @author Maximillian K. Beale
     */
    @Test
    void testUpdateNeed_Exception() throws Exception {
        Need newNeed = new Need("Vermillion", 10, 5.0, 0, "Essential");
        when(needDAO.updateNeed(newNeed)).thenThrow(new IOException("Test IO Exception"));

        ResponseEntity<Need> response = needController.updateNeed(newNeed);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
    
     /**
     * Test that the isInvalidNeed method detects and catches invald needs.
     * @author Maximillian K. Beale
    
    @Test
    void testIsInvalidNeed() {
        assertTrue(needController.isInvalidNeed(new Need(null, 10, 5.0, 0, "Essential")), "Name is null");
        assertTrue(needController.isInvalidNeed(new Need("", 10, 5.0, 0, "Essential")), "Name is empty");
        assertTrue(needController.isInvalidNeed(new Need("Food",0, 5.0, 0, "Essential")), "Quantity is zero");
        assertTrue(needController.isInvalidNeed(new Need("Food", 10, -5.0, 0, "Essential")), "Price is negative");
        assertTrue(needController.isInvalidNeed(new Need("Food", 10, 5.0, 2, "Essential")), "Invalid status");
        assertFalse(needController.isInvalidNeed(new Need("Food", 10, 5.0, 0, "Essential")), "Valid need");
    }
    */
    
}
