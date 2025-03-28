/*
 * Filename: Basket.java
 * The funding basket stores all of the helper's selected needs.
 * It serves as the medium for the Helpers to store and purchase needs.
 * @author Maximillian K. Beale
 */

 package com.ufund.models;

 import java.util.ArrayList;
 import java.util.List;
 import com.fasterxml.jackson.annotation.JsonProperty;
 
 public class Basket {
 
    static final String STRING_FORMAT = "Basket{helperID=%d, needIDs=%s}"; 
    /** The helper's ID */
     @JsonProperty("helperID") public int helperID;

     /** The list of IDs pointing to Need objects. */
     @JsonProperty("needIDs") public List<Integer> needIDs;
     
    /** Used to automatically assign a basket with a unique ID */
     private static int count = 0;
 
     /** Empty Constructor */
     public Basket(){}
     
     /**
      * Constructor
      * @param Integer List of Need IDs
      */
     public Basket(List<Integer> needIDs) {
         this.helperID = ++count;
         this.needIDs = needIDs;
     } 


     /**
      * Constructor used to create a basket with a known Helper ID but empty basket
      */
      public Basket(int helperID){
        this.helperID = helperID;
        this.needIDs = new ArrayList<>();
     }
 
     /**
      * gethelperID returns the helper's ID
      * @return  Helper ID
      */
     public int getHelperID() {
         return helperID;
     }
    
 
     /**
      * getNeedIDs returns an Integer List of the Need IDs
      * maybe change this to return a Need List instead?
      * @return  Integer List of the Need IDs
      */
     public List<Integer> getNeedIDs() {
         return needIDs;
     }

     /**
      * Update the Integer List of a Basket's Need IDs
      * @param needIDs
      */
     public void setNeedIDs(List<Integer> needIDs){
        this.needIDs = needIDs;
     }
 
 
     @Override
     public String toString() {
         return "Basket{" +
                 "helperID=" + helperID +
                 ", needIDs=" + needIDs +
                 '}';
     }
 
 }