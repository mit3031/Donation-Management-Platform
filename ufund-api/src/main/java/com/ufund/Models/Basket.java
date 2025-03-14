/*
 * Filename: Basket.java
 * The funding basket stores all of the helper's selected needs.
 * It serves as the medium for the Helpers to store and purchase needs.
 * @author Maximillian K. Beale
 */

 package com.ufund.models;

 import java.util.List;
 import java.util.ArrayList;
 import com.fasterxml.jackson.annotation.JsonProperty;
 
 public class Basket {
 
    static final String STRING_FORMAT = "Basket{HelperID='%s',NeedIDs='%d'}"; 
    /** The helper's ID */
     @JsonProperty("HelperID") public int helperID;

     /** The list of IDs (currently String Name) pointing to Need objects. */
     @JsonProperty("NeedIDs") public List<String> needIDs;
     
     public Basket(){}
 
 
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

     public void setHelperID(int helperID){
        this.helperID = helperID;
     }
    
 
     /**
      * getNeedIDs returns an String List of the Need IDs/ Names
      * maybe change this to return a Need List instead?
      * @return  String List of the Need IDs/ Names
      */
     public List<String> getNeedIDs() {
         return needIDs;
     }

     public void setNeedIDs(List<String> needIDs){
        this.needIDs = needIDs;
     }
 
 
     @Override
     public String toString() {
         return "Basket{" +
                 "helperID=" + helperID +
                 ", Needs='" + needIDs + '\'' +
                 '}';
     }
 
 }
 