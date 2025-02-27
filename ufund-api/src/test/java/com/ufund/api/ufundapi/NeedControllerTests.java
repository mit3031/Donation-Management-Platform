package com.ufund.api.ufundapi;

import com.ufund.api.NeedController;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.ufund.DAOs.NeedDAO;
import com.ufund.Models.Need;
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
     * Test that searchNeeds returns matching needs when they exist.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testSearchNeeds_Success() throws Exception {
        Need need1 = new Need("Food", 10, 5.0, 0, "Essential");
        Need need2 = new Need("Food Supplies", 20, 3.0, 0, "Essential");
        List<Need> needs = Arrays.asList(need1, need2);

        when(needDAO.searchNeeds("Food")).thenReturn(needs);

        ResponseEntity<List<Need>> response = needController.searchNeeds("Food");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(needDAO, times(1)).searchNeeds("Food");
    }

    /**
     * Test that searchNeeds returns an empty list when no matches are found.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testSearchNeeds_NoResults() throws Exception {
        when(needDAO.searchNeeds("NonExisting")).thenReturn(Collections.emptyList());

        ResponseEntity<List<Need>> response = needController.searchNeeds("NonExisting");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(needDAO, times(1)).searchNeeds("NonExisting");
    }

    /**
     * Test that searchNeeds returns an error when an exception occurs.
     * @throws Exception Throws an exception if the search fails.
     * @Author Spencer Griebel
     */
    @Test
    void testSearchNeeds_Exception() throws Exception {
        when(needDAO.searchNeeds("Error"))
                .thenThrow(new JsonProcessingException("Test exception") {});

        ResponseEntity<List<Need>> response = needController.searchNeeds("Error");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(needDAO, times(1)).searchNeeds("Error");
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
}
