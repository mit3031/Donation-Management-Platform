/*
 * Filename: Area.java
 * This class is primarily a data holder. 
 * Area has no active role in our system.
 * It is an area where the Reciever lives near,
 * and that connects them to the Reciever class.
 * In addition, each area may be a collection location.
 * @author Aidan Mayes Poduslo
 */

package com.ufund.Models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Area {
    
    static final String STRING_FORMAT = 
        "Area{City='%s', State='%s', County='%s', Pickup='%d', Country='%s'}";

    /** The City of the Area */ 
    @JsonProperty("City") private String City;

    /** The State the Area resides in */
    @JsonProperty("State") private String State;

    /** The County the Area resides in */
    @JsonProperty("County") private String County;

    /** Status of if this area is a pickup location (0 = No, 1 = Yes) */
    @JsonProperty("Pickup") private int Pickup;

    /** The Country the Area resides in */
    @JsonProperty("Country") private String Country;


    /**
     * Create a Area object using the parameters given
     * @param City      The City of the Area
     * @param State     The State the Area resides in
     * @param County    The County the Area resides in
     * @param Pickup    Status of if this area is a pickup location (0 = No, 1 = Yes)
     * @param Country   The Country the Area resides in
     * 
     * {@literal @}JsonProperty is used in serialization and deserialization of
     * the JSON object. All fields should be provided at runtime.
     */
    public Area(@JsonProperty("City") String City, 
    @JsonProperty("State") String State, @JsonProperty("County") String County, 
    @JsonProperty("Pickup") int Pickup, @JsonProperty("Country") String Country) {
        this.City = City;
        this.State = State;
        this.County = County;
        this.Pickup = Pickup;
        this.Country = Country;
    }


    /**
     * getCity returns the City of the Area
     * @return  String City of the Area
     */
    public String getCity() {
        return City;
    }


    /**
     * getState returns the State of the Area
     * @return  String State of the Area
     */
    public String getState() {
        return State;
    }


    /**
     * getCounty returns the County of the Area
     * @return  String County of the Area
     */
    public String getCounty() {
        return County;
    }


    /**
     * getPickup returns the Pickup of the Area
     * @return  Int Pickup of the Area
     */
    public int getPickup() {
        return Pickup;
    }


    /**
     * getCountry returns the Country of the Area
     * @return  String Country of the Area
     */
    public String getCountry() {
        return Country;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, City, State, County, Pickup, Country);
    }
}
