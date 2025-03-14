// package com.ufund.api;
// import com.ufund.dao.*;
// import com.ufund.models.Basket;
// import com.fasterxml.jackson.core.JsonProcessingException;
// import com.fasterxml.jackson.databind.exc.MismatchedInputException;

// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import java.io.FileNotFoundException;
// import java.io.IOException;
// import java.util.List;
// import java.util.logging.Level;
// import java.util.logging.Logger;

// import org.springframework.http.HttpStatus;
// import org.springframework.http.HttpStatusCode;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.ExceptionHandler;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;


// import com.ufund.dao.BasketDAO;

// @RestController
// @RequestMapping("basket")

// public class BasketController {
//     //Here will be the routing class for endpoints related to the funding basket.
//     private static final Logger LOG = Logger.getLogger(BasketController.class.getName());
//     private BasketDAO basketDAO;
    
//     /**
//      * Constructor for BasketController. 
//      * 
//      * @param BasketDAO 
//      */
//     public BasketController(BasketDAO basketDAO){
//         this.basketDAO = basketDAO;
//     }

//     /**
//      * Returns the basket contents for that specific helper using the UserID
//      *
//      * @param userID The user ID of the helper
//      * @return A response entity with a list of NeedId or a 404 not found if none exists in the basket
//      */
//     @GetMapping("/{userID}")
//     public ResponseEntity<List<Integer>> SeeBasketContents(@PathVariable int userID) {
//         LOG.info("GET /basket/" + userID);
//         try {
//             Basket basket = this.basketDAO.SeeBasketContents(userID);
//             if (basket != null) {
//                 // Return the list of Need IDs in the basket
//                 return new ResponseEntity<>(basket.getNeedIDs(), HttpStatus.OK);
//             } else {
//                 // Return 404 if the basket is not found
//                 return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//             }
//         } catch (Exception e) {
//             LOG.severe(e.getMessage());
//             return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

//      /**
//      * Adds a need to the user's basket.
//      *
//      * @param userID The user ID of the helper
//      * @param needID The ID of the need to add to the basket
//      * @return Response entity depending on true or false boolean
//      */
//     @PostMapping("/{userID}")
//     public ResponseEntity<String> addNeedToBasket(@PathVariable int userID, @RequestBody int needID) {
//         LOG.info("POST /basket/" + userID + " Add Need ID: " + needID);

//         try {
//             // Call the DAO to add the need to the list of Need ID's and get the return variable
//             boolean success = basketDAO.addNeedToBasket(userID, needID);

//             if (success) {
//                 return new ResponseEntity<>("Need added to basket", HttpStatus.OK);
//             } else {
//                 return new ResponseEntity<>("Failed to add need to basket", HttpStatus.INTERNAL_SERVER_ERROR);
//             }

//         } catch (Exception e) {
//             LOG.severe(e.getMessage());
//             return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

//     /**
//      * Removes a need from the user's basket.
//      *
//      * @param userID The user ID of the helper whose basket is being updated
//      * @param needID The ID of the need that has to be removed from the list of Need ID's in the basket
//      * @return Response entity showing success or failure
//      */
//     @DeleteMapping("/{userID}/{needID}")
//     public ResponseEntity<String> removeNeedFromBasket(@PathVariable int userID, @PathVariable int needID) {
//         LOG.info("DELETE /basket/" + userID + " Remove Need ID: " + needID);

//         try {
//             // call the dao function for removing a NeedId from the NeedId list
//             boolean success = basketDAO.removeNeedFromBasket(userID, needID);

//             if (success) { //depending on return values
//                 return new ResponseEntity<>("Need removed from basket", HttpStatus.OK);
//             } else {
//                 return new ResponseEntity<>("Failed to remove need from basket", HttpStatus.INTERNAL_SERVER_ERROR);
//             }

//         } catch (Exception e) {
//             LOG.severe(e.getMessage());
//             return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

//     /**
//      * Allows the user to purchase items from the funding basket
//      *
//      * @param userID The user ID of the helper who will purchase from the basket
//      * @return Response entity indicating success or failure
//      */
//     @PostMapping("/{userID}/purchase")
//     public ResponseEntity<String> purchaseBasket(@PathVariable int userID) {
//         LOG.info("POST /basket/" + userID + "/purchase");

//         try {
//             //Calls the DAO functions for purchase which will return a string indicating its status
//             String purchaseStatus = basketDAO.purchaseBasketContents(userID);

//             //If statements that cover the potential status responses
//             if ("success".equals(purchaseStatus)) {
//                 return new ResponseEntity<>("Basket contents purchased successfully", HttpStatus.OK);
//             } else if ("empty".equals(purchaseStatus)) {
//                 return new ResponseEntity<>("Your basket is empty", HttpStatus.NOT_FOUND);
//             } else if ("paymentFailed".equals(purchaseStatus)) {
//                 return new ResponseEntity<>("Payment failed due to invalid funds", HttpStatus.NOT_FOUND);
//             } else {
//                 return new ResponseEntity<>("Failed to purchase basket contents", HttpStatus.INTERNAL_SERVER_ERROR);
//             }

//         } catch (Exception e) {
//             LOG.severe(e.getMessage());
//             return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

//     /**
//      * Retrieves the purchase history from the given user
//      *
//      * @param userID The user ID for the specific purchase history that is being retrived.
//      * @return Response entity with the purchase history, in a list of strings, or message if empty.
//      */
//     @GetMapping("/{userID}/purchaseHistory")
//     public ResponseEntity<?> getPurchaseHistory(@PathVariable int userID) {
//         LOG.info("GET /basket/" + userID + "/purchaseHistory");

//         try {
//             // Getting the purchase history from the DAO which will be in a list of strings
//             List<String> purchaseHistory = basketDAO.getPurchaseHistory(userID);

//             if (purchaseHistory.isEmpty()) { // if the purchase history has nothing for this user
//                 return new ResponseEntity<>("Your purchase history is empty.", HttpStatus.OK);
//             }

//             return new ResponseEntity<>(purchaseHistory, HttpStatus.OK);

//         } catch (Exception e) {
//             LOG.severe(e.getMessage());
//             return new ResponseEntity<>("An error occurred", HttpStatus.INTERNAL_SERVER_ERROR);
//         }
//     }

// }