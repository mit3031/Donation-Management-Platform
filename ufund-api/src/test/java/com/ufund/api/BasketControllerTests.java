package com.ufund.api;

import com.ufund.api.BasketController;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.ufund.dao.BasketDAO;
import com.ufund.models.Basket;
import com.ufund.models.Need;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BasketControllerTests {

    @Mock
    private BasketDAO basketDAO;

    @InjectMocks
    private BasketController basketController;

    @Mock
    private HttpServletRequest request;


    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(basketController).build();
    }

    /**
    * Test that getAllBaskets returns baskets successfully when baskets are found.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllBaskets_Success() throws Exception {
        Basket basket1 = new Basket(Arrays.asList(101, 102));
        Basket basket2 = new Basket(Arrays.asList(103, 104));
        List<Basket> baskets = Arrays.asList(basket1, basket2);

        when(basketDAO.getAllBaskets()).thenReturn(baskets);

        ResponseEntity<?> response = basketController.getAllBaskets();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(baskets, response.getBody());
        verify(basketDAO, times(1)).getAllBaskets();
    }

    /**
    * Test that getAllBaskets returns NOT_FOUND when no baskets are found.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllBaskets_NotFound() throws Exception {
        when(basketDAO.getAllBaskets()).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = basketController.getAllBaskets();

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("No baskets found.", response.getBody());
        verify(basketDAO, times(1)).getAllBaskets();
    }

    /**
    * Test getAllBaskets handles IOException properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllBaskets_InternalServerError() throws Exception {
        when(basketDAO.getAllBaskets()).thenThrow(new IOException("Database connection failure"));

        ResponseEntity<?> response = basketController.getAllBaskets();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred while retrieving baskets.", response.getBody());
        verify(basketDAO, times(1)).getAllBaskets();
    }

    /**
    * Test that getBasket returns a basket successfully when the helper ID exists.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasket_Success() throws Exception {
        int helperID = 1;
        Basket basket = new Basket(Arrays.asList(101, 102));

        when(basketDAO.getBasket(helperID)).thenReturn(basket);

        ResponseEntity<?> response = basketController.getBasket(helperID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(basket, response.getBody());
        verify(basketDAO, times(1)).getBasket(helperID);
}

    /**
    * Test that getBasket returns NOT_FOUND when the helper ID does not exist.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasket_NotFound() throws Exception {
        int helperID = 2;

        when(basketDAO.getBasket(helperID)).thenReturn(null);

        ResponseEntity<?> response = basketController.getBasket(helperID);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Basket not found for helper ID: " + helperID, response.getBody());
        verify(basketDAO, times(1)).getBasket(helperID);
    }

    /**
    * Test getBasket handles IOException properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasket_InternalServerError() throws Exception {
        int helperID = 1;
        when(basketDAO.getBasket(helperID)).thenThrow(new IOException("Database connection failure"));

        ResponseEntity<?> response = basketController.getBasket(helperID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred while retrieving the basket.", response.getBody());
        verify(basketDAO, times(1)).getBasket(helperID);
    }

    /**
    * Test that getAllHelperIDs returns the helper IDs successfully when there are helpers.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllHelperIDs_Success() throws Exception {
        List<Integer> helperIDs = Arrays.asList(1, 2, 3);

        when(basketDAO.getAllHelperIDs()).thenReturn(helperIDs);

        ResponseEntity<?> response = basketController.getAllHelperIDs();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(helperIDs, response.getBody());
        verify(basketDAO, times(1)).getAllHelperIDs();
    }

    /**
    * Test getAllHelperIDs returns an empty list with a 404 status when no helper IDs are found
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllHelperIDs_NotFound() throws Exception {
        when(basketDAO.getAllHelperIDs()).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = basketController.getAllHelperIDs();

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof List); // Ensure it's still returning a list
        assertTrue(((List<?>) response.getBody()).isEmpty()); // Ensure the list is empty
        verify(basketDAO, times(1)).getAllHelperIDs();
    }

    /**
    * Test getAllHelperIDs handles IOException properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetAllHelperIDs_InternalServerError() throws Exception {
        when(basketDAO.getAllHelperIDs()).thenThrow(new IOException("Database connection failure"));

        ResponseEntity<?> response = basketController.getAllHelperIDs();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred while retrieving helper IDs.", response.getBody());
        verify(basketDAO, times(1)).getAllHelperIDs();
    }

    /**
    * Test that getBasketNeeds returns a list of needs when they exist.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeeds_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Water", 5, 1.5, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        when(basketDAO.getBasketNeeds(1)).thenReturn(needs);

        ResponseEntity<?> response = basketController.getBasketNeeds(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());
        verify(basketDAO, times(1)).getBasketNeeds(1);
    }

    /**
    * Test getBasketNeeds returns an empty list with a 404 status when no needs are found
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeeds_NotFound() throws Exception {
        int userID = 2;
    
        when(basketDAO.getBasketNeeds(userID)).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = basketController.getBasketNeeds(userID);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof List); // Ensure it's still returning a list
        assertTrue(((List<?>) response.getBody()).isEmpty()); // Ensure the list is empty
        verify(basketDAO, times(1)).getBasketNeeds(userID);
    }

    /**
    * Test getBasketNeeds handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeeds_InternalServerError() throws Exception {
        int userID = 1;

        when(basketDAO.getBasketNeeds(userID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = basketController.getBasketNeeds(userID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).getBasketNeeds(userID);
    }

    /**
    * Test that getBasketNeedIDs returns a list of need IDs when they exist.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeedIDs_Success() throws Exception {
        List<Integer> needIDs = Arrays.asList(101, 102, 103);

        when(basketDAO.getBasketNeedIDs(1)).thenReturn(needIDs);

        ResponseEntity<?> response = basketController.getBasketNeedIDs(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needIDs, response.getBody());
        verify(basketDAO, times(1)).getBasketNeedIDs(1);
    }

    /**
    * Test getBasketNeedIDs returns an empty list with a 200 status when no need IDs are found
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeedIDs_EmptyList() throws Exception {
        int userID = 2;
    
        when(basketDAO.getBasketNeedIDs(userID)).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = basketController.getBasketNeedIDs(userID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof List); // Ensure it's still returning a list
        assertTrue(((List<?>) response.getBody()).isEmpty()); // Ensure the list is empty
        verify(basketDAO, times(1)).getBasketNeedIDs(userID);
    }

    /**
    * Test getBasketNeedIDs handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeedIDs_InternalServerError() throws Exception {
        int userID = 1;

        when(basketDAO.getBasketNeedIDs(userID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = basketController.getBasketNeedIDs(userID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).getBasketNeedIDs(userID);
    }

    /**
    * Test that getBasketNeed returns a need when it exists in a basket.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeed_Success() throws Exception {
        Need need = new Need("Food", 10, 5.0, 0, "Essential");

        when(basketDAO.getNeed(101)).thenReturn(need);

        ResponseEntity<?> response = basketController.getBasketNeed(101);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
        verify(basketDAO, times(1)).getNeed(101);
    }

    /**
    * Test that getBasketNeed returns NOT_FOUND when the need is not found in any basket.
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeed_NotFound() throws Exception {
        when(basketDAO.getNeed(101)).thenReturn(null);

        ResponseEntity<?> response = basketController.getBasketNeed(101);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Need not found in any basket.", response.getBody());
        verify(basketDAO, times(1)).getNeed(101);
    }

    /**
    * Test getBasketNeed handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testGetBasketNeed_InternalServerError() throws Exception {
        int needID = 1;

        when(basketDAO.getNeed(needID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = basketController.getBasketNeed(needID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).getNeed(needID);
    }

    /**
    * Test that searchBasketByHelperID returns a basket when it exists for the given helper ID.
    * @Author Marvynn Talusan
    */
    @Test
    void testSearchBasketByHelperID_Success() throws Exception {
        Basket basket = new Basket(Arrays.asList(101, 102, 103)); // Example need IDs

        when(basketDAO.searchBaskets(1)).thenReturn(basket);

        ResponseEntity<?> response = basketController.searchBasketByHelperID(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(basket, response.getBody());
        verify(basketDAO, times(1)).searchBaskets(1);
    }

    /**
     * Test that searchBasketByHelperID returns NOT_FOUND when no basket is found.
    * @Author Marvynn Talusan
    */
    @Test
    void testSearchBasketByHelperID_NotFound() throws Exception {
        when(basketDAO.searchBaskets(1)).thenReturn(null);

        ResponseEntity<?> response = basketController.searchBasketByHelperID(1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("No basket found for the given helper ID.", response.getBody());
        verify(basketDAO, times(1)).searchBaskets(1);
    }

    /**
    * Test searchBasketByHelperID handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testSearchBasketByHelperID_InternalServerError() throws Exception {
        int helperID = 1;

        when(basketDAO.searchBaskets(helperID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = basketController.searchBasketByHelperID(helperID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).searchBaskets(helperID);
    }

    /**
    * Test that searchNeedsInBasket returns matching needs when they exist.
    * @Author Marvynn Talusan
    */
    @Test
    void testSearchNeedsInBasket_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        when(basketDAO.searchNeeds(1, "Food")).thenReturn(needs);

        ResponseEntity<?> response = basketController.searchNeedsInBasket(1, "Food");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());
        verify(basketDAO, times(1)).searchNeeds(1, "Food");
    }

    /**
    * Test that searchNeedsInBasket returns NOT_FOUND when no matching needs exist.
    * @Author Marvynn Talusan
    */
    @Test
        void testSearchNeedsInBasket_NotFound() throws Exception {
        when(basketDAO.searchNeeds(1, "NonExistent")).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = basketController.searchNeedsInBasket(1, "NonExistent");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("No needs matching the search term found.", response.getBody());
        verify(basketDAO, times(1)).searchNeeds(1, "NonExistent");
    }

    /**
    * Test searchNeedsInBasket handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testSearchNeedsInBasket_InternalServerError() throws Exception {
        int helperID = 1;
        String searchTerm = "medical";

        when(basketDAO.searchNeeds(helperID, searchTerm)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = basketController.searchNeedsInBasket(helperID, searchTerm);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).searchNeeds(helperID, searchTerm);
    }

    /**
    * Test that addBasket successfully adds a basket when the request is valid.
    * @Author Marvynn Talusan
    */
    @Test
    void testAddBasket_Success() throws Exception {
        List<Integer> needIDs = Arrays.asList(1, 2, 3);
        Basket newBasket = new Basket(needIDs);

        when(basketDAO.addBasket(newBasket)).thenReturn(true);

        ResponseEntity<String> response = basketController.addBasket(newBasket);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Basket added successfully", response.getBody());
        verify(basketDAO, times(1)).addBasket(newBasket);
    }

    /**
    * Test that addBasket returns BAD_REQUEST when the basket cannot be added.
    * @Author Marvynn Talusan
    */
    @Test
    void testAddBasket_Failure() throws Exception {
        List<Integer> needIDs = Arrays.asList(1, 2, 3);
        Basket newBasket = new Basket(needIDs);

        when(basketDAO.addBasket(newBasket)).thenReturn(false);

        ResponseEntity<String> response = basketController.addBasket(newBasket);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Failed to add basket. Basket may already exist or contain invalid Need IDs.", response.getBody());
        verify(basketDAO, times(1)).addBasket(newBasket);
    }

    /**
    * Test addBasket handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testAddBasket_InternalServerError() throws Exception {
        Basket newBasket = new Basket(Arrays.asList(101, 102));

        when(basketDAO.addBasket(newBasket)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = basketController.addBasket(newBasket);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).addBasket(newBasket);
    }

    /**
    * Test that removeBasket successfully deletes a basket when the given helper ID exists.
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveBasket_Success() throws Exception {
        int helperID = 1;

        when(basketDAO.removeBasket(helperID)).thenReturn(true);

        ResponseEntity<String> response = basketController.removeBasket(helperID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Basket deleted successfully", response.getBody());
        verify(basketDAO, times(1)).removeBasket(helperID);
    }

    /**
    * Test that removeBasket returns NOT_FOUND when the given helper ID does not exist.
    * @Author Marvynn Talusan
    */
    @Test
    void testremoveBasket_NotFound() throws Exception {
        int helperID = 1;

        when(basketDAO.removeBasket(helperID)).thenReturn(false);

        ResponseEntity<String> response = basketController.removeBasket(helperID);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Basket with given ID not found or deletion failed", response.getBody());
        verify(basketDAO, times(1)).removeBasket(helperID);
    }

    /**
    * Test removeBasket handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveBasket_InternalServerError() throws Exception {
        int helperID = 101;

        when(basketDAO.removeBasket(helperID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = basketController.removeBasket(helperID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).removeBasket(helperID);
    }

    /**
    * Test addNeedToBasket successfully adds a need to the user's basket
    * @Author Marvynn Talusan
    */
    @Test
    void testAddNeedToBasket_Success() throws Exception {
        int userID = 1;
        int needID = 101;

        when(basketDAO.addBasketNeed(userID, needID)).thenReturn(true);

        ResponseEntity<String> response = basketController.addNeedToBasket(userID, needID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basketDAO, times(1)).addBasketNeed(userID, needID);
    }

    /**
    * Test addNeedToBasket returns NOT_FOUND when the need cannot be added
    * @Author Marvynn Talusan
    */
    @Test
    void testAddNeedToBasket_NotFound() throws Exception {
        int userID = 2;
        int needID = 102;

        when(basketDAO.addBasketNeed(userID, needID)).thenReturn(false);

        ResponseEntity<String> response = basketController.addNeedToBasket(userID, needID);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(basketDAO, times(1)).addBasketNeed(userID, needID);
    }

    /**
    * Test addNeedToBasket handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testAddNeedToBasket_InternalServerError() throws Exception {
        int userID = 3;
        int needID = 103;

        when(basketDAO.addBasketNeed(userID, needID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = basketController.addNeedToBasket(userID, needID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).addBasketNeed(userID, needID);
    }

    /**
    * Test removeNeedFromBasket successfully removes a need from the user's basket
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBasket_Success() throws Exception {
        int userID = 1;
        int needID = 101;

        when(basketDAO.removeBasketNeed(userID, needID)).thenReturn(true);

        ResponseEntity<String> response = basketController.removeNeedFromBasket(userID, needID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basketDAO, times(1)).removeBasketNeed(userID, needID);
    }

    /**
    * Test removeNeedFromBasket returns NOT_FOUND when the need is not in the basket
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBasket_NotFound() throws Exception {
        int userID = 2;
        int needID = 102;

        when(basketDAO.removeBasketNeed(userID, needID)).thenReturn(false);

        ResponseEntity<String> response = basketController.removeNeedFromBasket(userID, needID);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(basketDAO, times(1)).removeBasketNeed(userID, needID);
    }

    /**
    * Test removeNeedFromBasket handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBasket_InternalServerError() throws Exception {
        int userID = 3;
        int needID = 103;

        when(basketDAO.removeBasketNeed(userID, needID)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = basketController.removeNeedFromBasket(userID, needID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).removeBasketNeed(userID, needID);
    }

    /**
    * Test removeNeedFromBaskets successfully removes the need from all baskets
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBaskets_Success() throws Exception {
        int needID = 101;
        List<Integer> helperIDs = Arrays.asList(1, 2, 3);

        when(basketDAO.getAllHelperIDs()).thenReturn(helperIDs);

        ResponseEntity<String> response = basketController.removeNeedFromBaskets(needID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basketDAO, times(1)).getAllHelperIDs();
        for (int helperID : helperIDs) {
            verify(basketDAO, times(1)).removeBasketNeed(helperID, needID);
        }
    }

    /**
    * Test removeNeedFromBaskets when no helpers exist (nothing to remove)
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBaskets_NoHelpers() throws Exception {
        int needID = 102;

        when(basketDAO.getAllHelperIDs()).thenReturn(Collections.emptyList());

        ResponseEntity<String> response = basketController.removeNeedFromBaskets(needID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basketDAO, times(1)).getAllHelperIDs();
        verify(basketDAO, never()).removeBasketNeed(anyInt(), eq(needID));
    }

    /**
    * Test removeNeedFromBaskets handles unexpected exceptions properly
    * @Author Marvynn Talusan
    */
    @Test
    void testRemoveNeedFromBaskets_InternalServerError() throws Exception {
        int needID = 103;

        when(basketDAO.getAllHelperIDs()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = basketController.removeNeedFromBaskets(needID);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred", response.getBody());
        verify(basketDAO, times(1)).getAllHelperIDs();
        verify(basketDAO, never()).removeBasketNeed(anyInt(), eq(needID));
    }

    /**
     * Tests successful purchase with valid parameters
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenSuccessful_ReturnsOk() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("SUCCESS");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(basketDAO).purchaseBasketN(1, 101, 2);
    }
    
    /**
     * Tests purchase when basket is empty
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenBasketEmpty_ReturnsBadRequest() throws IOException {
   
        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("EMPTY");

        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Basket is empty.", response.getBody());
    }
    
    /**
     * Tests purchase when need not found in basket
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenNeedNotFound_ReturnsNotFound() throws IOException {
  
        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("NEED_NOT_FOUND");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Need not found in the basket.", response.getBody());
    }
    
    /**
     * Tests purchase with invalid quantity
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenInvalidQuantity_ReturnsBadRequest() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("INVALID_QUANTITY");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Not enough quantity available for purchase.", response.getBody());
    }
    
    /**
     * Tests purchase with insufficient balance
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenInsufficientBalance_ReturnsBadRequest() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("INSUFFICIENT_BALANCE");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Insufficient balance.", response.getBody());
    }
    
    /**
     * Tests purchase when user has no basket
     * @Author
     */
    @Test
    void purchaseBasketNeed_WhenNoBasket_ReturnsNotFound() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("NO_BASKET");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User has no basket.", response.getBody());
    }
    
    /**
     * Tests handling of unexpected response codes
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenUnexpectedResult_ReturnsInternalError() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenReturn("UNKNOWN_CODE");
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected error occurred.", response.getBody());
    }
    
    /**
     * Tests exception handling during purchase
     * @Author Marvynn Talusan
     */
    @Test
    void purchaseBasketNeed_WhenIOException_ReturnsInternalError() throws IOException {

        when(basketDAO.purchaseBasketN(1, 101, 2)).thenThrow(new IOException("DB error"));
        
        ResponseEntity<String> response = basketController.purchaseBasketNeed(1, 101, 2);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An error occurred while processing the purchase.", response.getBody());
    }

    /**
     * Test that getUserPurchaseHistory returns 200 OK with purchase history when purchases exist.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_Success() throws Exception {
        List<String> mockHistory = Arrays.asList(
            "You bought 2 quantities of Notebook for $29.99 at 12/15/2023 02:30:45 PM",
            "You bought 1 quantities of Pencil for $1.99 at 12/15/2023 03:15:30 PM"
        );
        
        when(basketDAO.getUserPurchaseHistory(1)).thenReturn(mockHistory);

        mockMvc.perform(get("/basket/1/purchase-history"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0]", containsString("Notebook")))
            .andExpect(jsonPath("$[1]", containsString("Pencil")));
    }

    /**
     * Test that getUserPurchaseHistory returns 404 when no history exists.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_Empty() throws Exception {
        when(basketDAO.getUserPurchaseHistory(1)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/basket/1/purchase-history"))
            .andExpect(status().isNotFound())
            .andExpect(content().string(containsString("No purchase history found")));
    }

    /**
     * Test that getUserPurchaseHistory returns 500 when DAO throws IOException.
     * @Author Marvynn Talusan
     */
    @Test
    void testGetUserPurchaseHistory_IOException() throws Exception {
        when(basketDAO.getUserPurchaseHistory(1))
            .thenThrow(new IOException("Test error"));

        mockMvc.perform(get("/basket/1/purchase-history"))
            .andExpect(status().isInternalServerError())
            .andExpect(content().string(containsString("An error occurred")));
    }

}
