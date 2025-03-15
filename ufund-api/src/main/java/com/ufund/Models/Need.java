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
    static final String STRING_FORMAT = "Need{Name='%s', Quantity=%d, " +
        "Price=%.2f, Status=%d, Category='%s'}";

    /** The need's ID */
    @JsonProperty("NeedID") public int needID;

    /** The name of the need */
    public String name;

    /** The amount of need requested */
    public int quantity;

    /** The price of a single need held as a double */
    public double price;

    /** Status if the need is fulfilled or not  */
    public int status;

    /** Category: service or object */
    public String category;


    /** Empty need constructor for JSON use */
    public Need(){}

    private static int count = 0;


    /**
     * Need constructor, adds arguments passed to the need object. 
     * @param Name  String holding the name of the need, should be unique
     * @param Quantity  Integer containing how much of the need is requested
     * @param Price Price of a singular unit of the need
     * @param Status    Status of the need: Fulfilled or not (1 or 0)
     * @param Category  Service or Phyisical object
     */
    public Need(String Name, int quantity, double Price, int Status, String category) {
        this.needID = ++count;
        this.name = Name;
        this.quantity = quantity;
        this.price = Price;
        this.status = Status;
        this.category = category;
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
        return name;
    }


    /**
     * setName changes the name of the need
     * @param Name  String holding new name of the need
     */
    public void setName(String Name) {
        this.name = Name;
    }


    /**
     * getQuantity returns the quantity requested
     * @return  integer holding quantity
     */
    public int getQuantity() {
        return this.quantity;
    }


    /**
     * setQuantity adjusts the quantity of the need
     * @param Quantity  integer holding new quantity
     */
    public void setQuantity(int Quantity) {
        this.quantity = Quantity;
    }


    /**
     * getPrice returns the price of a single need
     * @return  double holding price of unit need
     */
    public double getPrice() {
        return price;
    }


    /**
     * setPrice updates the price of a singular need
     * @param Price double holding new price of need
     */
    public void setPrice(double Price) {
        this.price = Price;
    }


    /**
     * getStatus returns the status of the need
     * @return  0 for not fulfilled, 1 for fulfilled
     */
    public int getStatus() {
        return status;
    }


    /**
     * setStatus changes the status of the need
     * We expect the input to be a 0 or 1, should be
     * checked by function calling this.
     * @param Status 0 (not fulfilled) or 1 (fulfilled)
     */
    public void setStatus(int Status) {
            this.status = Status;        
    }


    /**
     * getCategory returns a string holding the category of the need
     * @return  String holding category type
     */
    public String getCategory() {
        return category;
    }


    /**
     * setCategory changes the category to the argument
     * We expect the input to be in proper formatting.
     * @param Category  String holding new category of need
     */
    public void setCategory(String Category) {
        this.category = Category;
    }


    @Override
    public String toString() {
        // Need is given in a format similar to JSON
        return "Need{" +
                "Name='" + name + '\'' +
                ", Quantity=" + quantity +
                ", Price=" + price +
                ", Status=" + status +
                ", Category='" + category + '\'' +
                '}';
    }
    
}
