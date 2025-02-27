/*
 * Filename: Receiver.java
 * Recievers request needs, leading to the creation
 * of new needs or the addition of a quantity of an 
 * already existing need.
 * They also hold an alias, phone number, and name.
 * They have a relation to the area class, which
 * designates where they live.
 * @author Aidan Mayes Poduslo
 */

package com.ufund.Models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Receiver {

    /** The standard String Format */
    static final String STRING_FORMAT = "Receiver{Name='%s', " + 
    "Alias='%s', Number='%s', Area='%s'}";
    
    /** The name of the Receiver */
    @JsonProperty("Name") private String Name;

    /** The Alias of the Receiver */
    @JsonProperty("Alias") private String Alias;

    // could be a long if we need. 
    // number doesnt have functionality so far so may even delete
    /** The Phone Number of the Receiver */
    @JsonProperty("Number") private String Number;

    /** The {@linkplain Area Area} of the Receiver */
    @JsonProperty("Area") private Area Area;

    /**
     * Create a Receiver object using the parameters given
     * @param Name      The Name of the Receiver
     * @param Alias     The Alias of the Receiver
     * @param Number    The Phone Number of the Receiver
     * @param Area      The {@linkplain Area Area} of the Receiver
     * 
     * {@literal @}JsonProperty is used in serialization and deserialization of
     * the JSON object. All fields should be provided at runtime.
     */
    public Receiver(@JsonProperty("Name") String Name, 
    @JsonProperty("Alias") String Alias, @JsonProperty("Number") String Number,
    @JsonProperty("Area") Area Area)  {
        this.Name = Name;
        this.Alias = Alias;
        this.Number = Number; 
        this.Area = Area;
    }


    /**
     * getName returns the name of the Receiver
     * @return  String name of Receiver
     */
    public String getName() {
        return Name;
    }


    /**
     * setName changes the name of the Receiver
     * @param name  String holding new name of the Receiver
     */
    public void setName(String name) {
        Name = name;
    }


    /**
     * getAlias returns the Alias of the Receiver
     * @return  String Alias of Receiver
     */
    public String getAlias() {
        return Alias;
    }


    /**
     * setAlias changes the Alias of the Receiver
     * @param alias  String holding new Alias of the Receiver
     */
    public void setAlias(String alias) {
        Alias = alias;
    }


    /**
     * getNumber returns the Number of the Receiver
     * @return  String Number of Receiver
     */
    public String getNumber() {
        return Number;
    }


    /**
     * setNumber changes the Number of the Receiver
     * @param number  String holding new Number of the Receiver
     */
    public void setNumber(String number) {
        Number = number;
    }


    /**
     * getArea returns the {@linkplain Area Area} object of the Reciever
     * @return {@link Area Area} of the Receiver
     */
    public Area getArea() {
        return Area;
    }


    /**
     * setArea changes the {@linkplain Area area} of the Reciever
     * @param area  new {@link Area area} of the Receiver
     */
    public void setArea(Area area) {
        this.Area = area;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, Name, Alias, Number, Area);
    }
}
