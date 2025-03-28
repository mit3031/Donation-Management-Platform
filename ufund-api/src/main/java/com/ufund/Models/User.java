/*
 * Filename: User.java
 * User object used to store username, id, and role type.
 * Used in application authentication and authorization functions.
 * @author Spencer Griebel
 */



package com.ufund.models;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)

public class User {

    @JsonProperty private int userID;
    @JsonProperty private String username;
    @JsonProperty private int role;
    @JsonProperty private double balance;

    private static int count = 0;

    /** Empty User constructor used for JSON use */
    public User() {
    }

    /**
     * User constructor
     * @param userID ID of the user, used to link a user to a storage basket
     * @param Username Username of a user, used for login attempts
     * @param role Role of the user used for authorization. 1 = helper, and 2 = manager
     * @param Balance Balance of a user
     */
    public User(String Username, int Role) {
        this.userID = count++;
        this.username = Username;
        this.role = Role;
        this.balance = 0.0;
    }

    /**
     * Getter for the User object ID
     * @return Returns the ID of the user
     */
    public int getUserID() {
        return userID;
    }

    /**
     * Setter for the User object ID
     * @param id
     */
    public void setUserID(int id){
        this.userID = id;
    }

    /**
     * Getter for the User object username
     * @return Returns the username of the user
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for the User object role
     * @return Returns the role of the user
     */
    public int getRole() {
        return role;
    }

    /**
     * Getter for the User object balance
     * @return Returns the balance of the user
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Setter for the User object balance
     * @return Sets the balance of the user to a specific value
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString(){
        return "User{" +
                 "userID=" + userID +
                 ", username=" + username +
                 ", role=" + role +
                 ", balance=" + balance +
                 '}';
    }
}
