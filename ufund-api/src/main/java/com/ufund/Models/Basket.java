/*
 * Filename: Cupboard.java
 * The funding basket stores all of the helper's selected needs.
 * It serves as the medium for the Helpers to store and purchase needs.
 * @author Maximillian K. Beale
 */

 package com.ufund.models;

 import java.util.List;
 
 public class Basket {
 
     /** The list of IDs (currently String Name) pointing to Need objects. */
     private List<String> needIDs;
 
     /** The helper's ID */
     private int helperID;
 
 
     /**
      * Constructor
      * @param helperID  String holding the helper's ID/ Name
      * @param String List of Need IDs/ Names
      */
     public Basket(int helperID, List<String> needIDs) {
         this.helperID = helperID;
         this.needIDs = needIDs;
     }
 
 
     /**
      * gethelperID returns the helper's ID
      * @return  Helper ID
      */
     public int getHelperID() {
         return helperID;
     }
    
 
     /**
      * getNeedIDs returns an String List of the Need IDs/ Names
      * maybe change this to return a Need List instead?
      * @return  String List of the Need IDs/ Names
      */
     public List<String> getNeedIDs() {
         return needIDs;
     }
 
 
     @Override
     public String toString() {
         return "Basket{" +
                 "helperID=" + helperID +
                 ", Needs='" + needIDs + '\'' +
                 '}';
     }
 
 }
 