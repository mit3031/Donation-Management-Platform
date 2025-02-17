/*
 * Filename: Cupboard.java
 * Cupboard stores the needs as a list.
 * It serves as the medium for the user to access the needs through.
 * There should only be 1 instance of the cupboard.
 * @author 
 * @author Aidan Mayes Poduslo
 */

 package com.ufund.Models;

 import java.util.List;
 
 public class Cupboard {
 
     /** The list of needs */
     private List<Need> needs;
 
     /** The name of the cupboard */
     private String Name;
 
     /** The list of receivers */
     private List<Receiver> receivers;
 
 
     /**
      * Alternate constructor for the cupboard.
      * Holds just the name, where this should then
      * be taken by a controller. Here, it will use the
      * DAO to get the current needs and receivers to add.
      * @param name  String holding the name of the cupboard.
      */
     public Cupboard(String name) {
         this.Name = name;
         // rest will be added by DAO and Controller operations
     }
 
 
     /**
      * Constructor for the cupboard. Assigns the arguments
      * passed into the attributes of the class.
      * @param name  String holding the name
      * @param needs List of needs
      * @param receivers List of recievers registered in the system.
      */
     public Cupboard(String name, List<Need> needs, List<Receiver> receivers) {
         this.Name = name;
         this.needs = needs; 
         this.receivers = receivers;
     }
 
 
     /**
      * getNeeds returns the list of needs
      * @return  list of needs in the cupboard
      */
     public List<Need> getNeeds() {
         return needs;
     }
    
 
     /**
      * getName returns the name of cupboard
      * @return  String name of cupboard
      */
     public String getName() {
         return Name;
     }
   
 
     /**
      * getReceivers returns all receivers in the system
      * @return  list of receievers
      */
     public List<Receiver> getReceivers() {
         return receivers;
     }
 
 
     @Override
     public String toString() {
         return "Cupboard{" +
                 "needs=" + needs +
                 ", Name='" + Name + '\'' +
                 ", receivers=" + receivers +
                 '}';
     }
 
 }