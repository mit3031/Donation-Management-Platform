package com.ufund.api;
import com.ufund.dao.*;
import com.ufund.models.Basket;
import com.ufund.models.Need;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.ufund.dao.BasketDAO;

@RestController
@RequestMapping("basket")

public class BasketController {
    //Here will be the routing class for endpoints related to the funding basket.
    private static final Logger LOG = Logger.getLogger(BasketController.class.getName());
    private BasketDAO basketDAO;
    
    /**
     * Constructor for BasketController. 
     * 
     * @param BasketDAO 
     */
    public BasketController(BasketDAO basketDAO){
        this.basketDAO = basketDAO;
    }

    /**
     * Retrieves all funding baskets.
     *
     * @return Response entity with a list of all baskets or an appropriate error response.
    */
    @GetMapping("/all")
    public ResponseEntity<?> getAllBaskets() {
        LOG.info("GET /basket/all");
        try {
            List<Basket> baskets = basketDAO.getAllBaskets();

            if (baskets.isEmpty()) {
                return new ResponseEntity<>("No baskets found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(baskets, HttpStatus.OK);

        } catch (IOException e) {
            LOG.severe("Error reading baskets: " + e.getMessage());
            return new ResponseEntity<>("An error occurred while retrieving baskets.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a specific basket for a helper by user ID.
     *
     * @param helperID The user ID of the helper.
     * @return Response entity with the basket or an appropriate error response.
    */
    @GetMapping("/helper/{helperID}")
    public ResponseEntity<?> getBasket(@PathVariable int helperID) {
        LOG.info("GET /basket/helper/" + helperID);

        try {
            Basket basket = basketDAO.getBasket(helperID);

            if (basket == null) {
                return new ResponseEntity<>("Basket not found for helper ID: " + helperID, HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(basket, HttpStatus.OK);

        } catch (IOException e) {
            LOG.severe("Error retrieving basket: " + e.getMessage());
            return new ResponseEntity<>("An error occurred while retrieving the basket.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a list of all helper IDs that have baskets.
     *
     * @return Response entity with a list of helper IDs or an appropriate error response.
    */
    @GetMapping("/helpers")
    public ResponseEntity<?> getAllHelperIDs() {
        LOG.info("GET /basket/helpers");

        try {
            List<Integer> helperIDs = basketDAO.getAllHelperIDs();

            if (helperIDs.isEmpty()) {
                return new ResponseEntity<>(helperIDs, HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(helperIDs, HttpStatus.OK);

        } catch (IOException e) {
            LOG.severe("Error retrieving helper IDs: " + e.getMessage());
            return new ResponseEntity<>("An error occurred while retrieving helper IDs.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves the list of needs in the user's basket.
     *
     * @param userID The user ID of the helper whose basket needs are being retrieved.
     * @return A response entity containing the list of needs, or an appropriate message if the basket is empty or does not exist.
    */
    @GetMapping("/{userID}/needs")
    public ResponseEntity<?> getBasketNeeds(@PathVariable int userID) {
        LOG.info("GET /basket/" + userID + "/needs");

        try {
            List<Need> needs = basketDAO.getBasketNeeds(userID);

            if (needs.isEmpty()) { // If the basket is empty or does not exist
                return new ResponseEntity<>(needs, HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(needs, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves the list of need IDs in the user's basket.
     *
     * @param userID The user ID of the helper whose basket need IDs are being retrieved.
     * @return A response entity containing the list of need IDs, or an appropriate message an exception occurs.
    */
    @GetMapping("/{userID}/need-ids")
    public ResponseEntity<?> getBasketNeedIDs(@PathVariable int userID) {
        LOG.info("GET /basket/" + userID + "/need-ids");

        try {
            List<Integer> needIDs = basketDAO.getBasketNeedIDs(userID);

            if (needIDs == null || needIDs.isEmpty()) {
                // this is the same as the good condition but it may be changed later
                return new ResponseEntity<>(needIDs, HttpStatus.OK);
            }
            return new ResponseEntity<>(needIDs, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Retrieves a need by its ID from the funding basket.
     *
     * @param needID The ID of the need to retrieve.
     * @return A response entity containing the need object, or a NOT FOUND message if the need doesn't exist.
    */
    @GetMapping("/baskets/needs/{needID}")
    public ResponseEntity<?> getBasketNeed(@PathVariable int needID) {
        LOG.info("GET /baskets/needs/" + needID);

        try {
            Need need = basketDAO.getNeed(needID);
            if (need == null) {
                return new ResponseEntity<>("Need not found in any basket.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(need, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for a basket by helper ID.
     *
     * @param helperID The helper ID to search for.
     * @return A response entity containing the basket if found, or a NOT FOUND message if no matching basket exists.
    */
    @GetMapping("/baskets/search/{helperID}")
    public ResponseEntity<?> searchBasketByHelperID(@PathVariable int helperID) {
        LOG.info("GET /baskets/search/" + helperID);

        try {
            Basket basket = basketDAO.searchBaskets(helperID);
            if (basket == null) {
                return new ResponseEntity<>("No basket found for the given helper ID.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(basket, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Searches for needs within the user's basket based on a search term.
     *
     * @param helperID The helper ID to search within their basket.
     * @param searchTerm The search term to look for within the need names.
     * @return A response entity containing a list of matching needs or a message if no matches found.
     */
    @GetMapping("/{helperID}/searchNeeds")
    public ResponseEntity<?> searchNeedsInBasket(@PathVariable int helperID, @RequestParam String searchTerm) {
        LOG.info("GET /basket/" + helperID + "/searchNeeds?searchTerm=" + searchTerm);

        try {
            List<Need> matchingNeeds = basketDAO.searchNeeds(helperID, searchTerm);
            if (matchingNeeds.isEmpty()) {
                return new ResponseEntity<>("No needs matching the search term found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(matchingNeeds, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Adds a new basket for the specified user.
     *
     * @param newBasket The new Basket object to add.
     * @return Response entity indicating success or failure.
    */
    @PostMapping("/add")
    public ResponseEntity<String> addBasket(@RequestBody Basket newBasket) {
        LOG.info("POST /basket/add");

        try {
            // Call the DAO function to add the new basket
            boolean success = basketDAO.addBasket(newBasket);

            if (success) {
                return new ResponseEntity<>("Basket added successfully", HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>("Failed to add basket. Basket may already exist or contain invalid Need IDs.", HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deletes a basket by its helperID.
     *
     * @param helperID The ID of the helper whose basket should be deleted.
     * @return Response entity indicating success or failure.
     */
    @DeleteMapping("/delete/{helperID}")
    public ResponseEntity<String> removeBasket(@PathVariable int helperID) {
        LOG.info("DELETE /basket/delete/{}" + helperID);

        try {
            // Call the DAO function to delete the basket
            boolean success = basketDAO.removeBasket(helperID);
            if (success) {
                return new ResponseEntity<>("Basket deleted successfully", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Basket with given ID not found or deletion failed", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

     /**
     * Adds a need to the user's basket.
     *
     * @param userID The user ID of the helper
     * @param needID The ID of the need to add to the basket
     * @return Response entity depending on true or false boolean
     */
    @PostMapping("/{userID}")
    public ResponseEntity<String> addNeedToBasket(@PathVariable int userID, @RequestBody int needID) {
        LOG.info("POST /basket/" + userID + " Add Need ID: " + needID);

        try {
            // Call the DAO to add the need to the list of Need ID's and get the return variable
            boolean success = basketDAO.addBasketNeed(userID, needID);

            if (success) {
                return new ResponseEntity<>(HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Removes a need from the user's basket.
     *
     * @param userID The user ID of the helper whose basket is being updated
     * @param needID The ID of the need that has to be removed from the list of Need ID's in the basket
     * @return Response entity showing success or failure
     */
    @DeleteMapping("/{userID}/{needID}")
    public ResponseEntity<String> removeNeedFromBasket(@PathVariable int userID, @PathVariable int needID) {
        LOG.info("DELETE /basket/" + userID + " Remove Need ID: " + needID);

        try {
            // call the dao function for removing a NeedId from the NeedId list
            boolean success = basketDAO.removeBasketNeed(userID, needID);

            if (success) { //depending on return values
                return new ResponseEntity<>(HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Removes a need from all baskets
     * @author Aidan Mayes Poduslo
     * @param needID The ID of the need that has to be removed
     * @return Response entity showing success or failure
     */
    @DeleteMapping("/{needID}")
    public ResponseEntity<String> removeNeedFromBaskets(@PathVariable int needID) {
        LOG.info("DELETE /basket/Remove Need ID: " + needID);

        try {
            // get all helperid's
            List<Integer> helperIDs = basketDAO.getAllHelperIDs();

            for (Integer userID : helperIDs) {
                // call the dao function for removing a NeedId from the NeedId list
                // we do not look at the return value, because DAO can also return false
                // if we have no helpers or if its already deleted,
                // any exceptions are caught outside
                basketDAO.removeBasketNeed(userID, needID);
            }
            
            // if we escape means no exceptions, which implies all needs were deleted!
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // BELOW IS UNDER REVISION
    /**
    * Handles the purchase of a specific need from a helper's basket.
    * @Author Marvynn Talusan
    */
    
    @PostMapping("/{helperID}/purchase/{needID}")
    public ResponseEntity<String> purchaseBasketNeed(
        @PathVariable int helperID,
        @PathVariable int needID,
        @RequestParam int quantity) {
    
        LOG.info("POST /basket/" + helperID + "/purchase/" + needID + "?quantity=" + quantity);
    
        try {
            String result = basketDAO.purchaseBasketN(helperID, needID, quantity);
        
            switch (result) {
                case "SUCCESS":
                    return new ResponseEntity<>("Purchase successful.", HttpStatus.OK);
                case "EMPTY":
                    return new ResponseEntity<>("Basket is empty.", HttpStatus.BAD_REQUEST);
                case "NEED_NOT_FOUND":
                    return new ResponseEntity<>("Need not found in the basket.", HttpStatus.NOT_FOUND);
                case "INVALID_QUANTITY":
                    return new ResponseEntity<>("Not enough quantity available for purchase.", HttpStatus.BAD_REQUEST);
                case "INSUFFICIENT_BALANCE":
                    return new ResponseEntity<>("Insufficient balance.", HttpStatus.BAD_REQUEST);
                case "NO_BASKET":
                    return new ResponseEntity<>("HelperID has no basket.", HttpStatus.NOT_FOUND);
                default:
                    return new ResponseEntity<>("Unexpected error occurred.", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        
        } catch (IOException e) {
            LOG.severe("Error processing purchase: " + e.getMessage());
            return new ResponseEntity<>("An error occurred while processing the purchase.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
    * Retrieves the purchase history of a user.
    * @Author Marvynn Talusan
    */
    @GetMapping("/{userId}/purchase-history")
    public ResponseEntity<?> getUserPurchaseHistory(@PathVariable int userId) {
        LOG.info("GET /basket/" + userId + "/purchase-history");

        try {
            List<String> history = basketDAO.getUserPurchaseHistory(userId);

            if (history.isEmpty()) {
                return new ResponseEntity<>("No purchase history found for user ID " + userId, HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(history, HttpStatus.OK);
        
        } catch (IOException e) {
            LOG.severe("Error retrieving purchase history: " + e.getMessage());
            return new ResponseEntity<>("An error occurred while retrieving purchase history.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * Retrieves the purchase history from the given user
     *
     * @param userID The user ID for the specific purchase history that is being retrived.
     * @return Response entity with the purchase history, in a list of strings, or message if empty.
     
    @GetMapping("/{userID}/purchaseHistory")
    public ResponseEntity<?> getPurchaseHistory(@PathVariable int userID) {
        LOG.info("GET /basket/" + userID + "/purchaseHistory");

        try {
            // Getting the purchase history from the DAO which will be in a list of strings
            List<String> purchaseHistory = basketDAO.getPurchaseHistory(userID);

            if (purchaseHistory.isEmpty()) { // if the purchase history has nothing for this user
                return new ResponseEntity<>("Your purchase history is empty.", HttpStatus.OK);
            }

            return new ResponseEntity<>(purchaseHistory, HttpStatus.OK);

        } catch (Exception e) {
            LOG.severe(e.getMessage());
            return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    */
}
