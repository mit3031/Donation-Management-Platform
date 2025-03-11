/*
 * Filename: Cupboard.java
 * The funding basket stores all of the helper's selected needs.
 * It serves as the medium for the Helpers to store and purchase needs.
 * @author Maximillian K. Beale
 */

 package com.ufund.models;

 import java.util.List;
 
 public class Basket {
 
     /** The list of IDs pointing to actual Need objects. */
     private List<Integer> needIDs;
 
     /** The helper's ID */
     private int userID;
 
 
     /**
      * Constructor for the basket. Assigns the arguments
      * passed into the attributes of the class.
      * @param userID  Integer holding the helper's ID
      * @param Integer List of Need IDs
      */
     public Basket(int userID, List<Integer> needIDs) {
         this.userID = userID;
         this.needIDs = needIDs;
     }
 
 
     /**
      * getUserID returns the helper's ID
      * @return  Helper ID
      */
     public int getUserID() {
         return userID;
     }
    
 
     /**
      * getNeedIDs returns an Integer List of the Need IDs
      * maybe change this to return a Need List instead?
      * @return  Integer List of the Need IDs
      */
     public List<Integer> getNeedIDs() {
         return needIDs;
     }
 
 
     @Override
     public String toString() {
         return "Basket{" +
                 "userID=" + userID +
                 ", Needs='" + needIDs + '\'' +
                 '}';
     }
 
 }
 