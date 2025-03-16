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
    static final String STRING_FORMAT = "Need{needID='%d', name='%s', quantity=%d, " +
        "price=%.2f, status=%d, category='%s'}";

    /** The need's ID */
    @JsonProperty("needID") public int needID;

    /** The name of the need */
    @JsonProperty("name") public String name;

    /** The amount of need requested */
    @JsonProperty("quantity") public int quantity;

    /** The price of a single need held as a double */
    @JsonProperty("price") public double price;

    /** status if the need is fulfilled or not  */
    @JsonProperty("status") public int status;

    /** category: service or object */
    @JsonProperty("category") public String category;

    /** Empty need constructor for JSON use */
    public Need(){}


    /**
     * Need constructor, adds arguments passed to the need object. 
     * @param name  String holding the name of the need, should be unique
     * @param quantity  Integer containing how much of the need is requested
     * @param price price of a singular unit of the need
     * @param status    status of the need: Fulfilled or not (1 or 0)
     * @param category  Service or Phyisical object
     */
    public Need(String name, int quantity, double price, int status, String category) {
        this.needID = 99;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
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
     * setNeedID changes the ID of the need
     * @param needID  int holding new ID of the need
     */
    public void setNeedID(int needID){
        this.needID = needID;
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
     * @param name  String holding new name of the need
     */
    public void setName(String name) {
        this.name = name;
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
     * @param quantity  integer holding new quantity
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }


    /**
     * getPrice returns the price of a single need
     * @return  double holding price of unit need
     */
    public double getPrice() {
        return this.price;
    }


    /**
     * setPrice updates the price of a singular need
     * @param price double holding new price of need
     */
    public void setPrice(double price) {
        this.price = price;
    }


    /**
     * getStatus returns the status of the need
     * @return  0 for not fulfilled, 1 for fulfilled
     */
    public int getStatus() {
        return this.status;
    }


    /**
     * setStatus changes the status of the need
     * We expect the input to be a 0 or 1, should be
     * checked by function calling this.
     * @param status 0 (not fulfilled) or 1 (fulfilled)
     */
    public void setStatus(int status) {
            this.status = status;        
    }


    /**
     * getCategory returns a string holding the category of the need
     * @return  String holding category type
     */
    public String getCategory() {
        return this.category;
    }


    /**
     * setCategory changes the category to the argument
     * We expect the input to be in proper formatting.
     * @param category  String holding new category of need
     */
    public void setCategory(String category) {
        this.category = category;
    }


    @Override
    public String toString() {
        // Need is given in a format similar to JSON
        return "Need{" +
                "needID'" + needID + '\'' +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", status=" + status +
                ", category='" + category + '\'' +
                '}';
    }
    
}
