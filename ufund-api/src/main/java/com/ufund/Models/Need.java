/*
 * Filename: Need.java
 * Need is the unit object of our system.
 * Recievers request needs, leading to the creation
 * of new needs or the addition of a quantity of an 
 * already existing need.
 * Helpers see needs through the funding basket, they
 * should not be able to directly access an individual need.
 * @author
 * @author Aidan Mayes Poduslo
 */

package com.ufund.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Need {

    // TODO: Make this visable to the tests in this format
    static final String STRING_FORMAT = "Need{NeedID='%d', Name='%s', Quantity=%d, " +
        "Price=%.2f, Status=%d, Category='%s'}";

    /** The need's ID */
    @JsonProperty("NeedID") public int needID;

    /** The name of the need */
    @JsonProperty("Name") public String Name;

    /** The amount of need requested */
    @JsonProperty("Quantity") public int Quantity;

    /** The price of a single need held as a double */
    @JsonProperty("Price") public double Price;

    /** Status if the need is fulfilled or not  */
    @JsonProperty("Status") public int Status;

    /** Category: service or object */
    @JsonProperty("Category") public String Category;


    /** Empty need constructor for JSON use */
    public Need(){}

    private static int count = 0;


    /**
     * Need constructor, adds arguments passed to the need object. 
     * @param Name  String holding the name of the need, should be unique
     * @param Quantity  Integer containing how much of the need is requested
     * @param Price Price of a singular unit of the need
     * @param Status    Status of the need: Fulfilled or not (1 or 0)
     * @param category  Service or Phyisical object
     */
    public Need(String Name, int Quantity, double Price, int Status, String category) {
        this.needID = ++count;
        this.Name = Name;
        this.Quantity = Quantity;
        this.Price = Price;
        this.Status = Status;
        this.Category = category;
    };

    /**
     * getNeedID returns the Need's ID
     * @return int ID of need
     */
    public int getNeedID(){
        return needID;
    }

    /**
     * getName returns the name of the Need
     * @return  String name of need
     */
    public String getName() {
        return Name;
    }


    /**
     * setName changes the name of the need
     * @param name  String holding new name of the need
     */
    public void setName(String name) {
        Name = name;
    }


    /**
     * getQuantity returns the quantity requested
     * @return  integer holding quantity
     */
    public int getQuantity() {
        return Quantity;
    }


    /**
     * setQuantity adjusts the quantity of the need
     * @param quantity  integer holding new quantity
     */
    public void setQuantity(int quantity) {
        Quantity = quantity;
    }


    /**
     * getPrice returns the price of a single need
     * @return  double holding price of unit need
     */
    public double getPrice() {
        return Price;
    }


    /**
     * setPrice updates the price of a singular need
     * @param Price double holding new price of need
     */
    public void setPrice(double Price) {
        this.Price = Price;
    }


    /**
     * getStatus returns the status of the need
     * @return  0 for not fulfilled, 1 for fulfilled
     */
    public int getStatus() {
        return Status;
    }


    /**
     * setStatus changes the status of the need
     * We expect the input to be a 0 or 1, should be
     * checked by function calling this.
     * @param Status 0 (not fulfilled) or 1 (fulfilled)
     */
    public void setStatus(int Status) {
            this.Status = Status;        
    }


    /**
     * getCategory returns a string holding the category of the need
     * @return  String holding category type
     */
    public String getCategory() {
        return Category;
    }


    /**
     * setCategory changes the category to the argument
     * We expect the input to be in proper formatting.
     * @param category  String holding new category of need
     */
    public void setCategory(String category) {
        Category = category;
    }


    @Override
    public String toString() {
        // Need is given in a format similar to JSON
        return "Need{" +
                "NeedID'" + needID + '\'' +
                ", Name='" + Name + '\'' +
                ", Quantity=" + Quantity +
                ", Price=" + Price +
                ", Status=" + Status +
                ", Category='" + Category + '\'' +
                '}';
    }
    
}
