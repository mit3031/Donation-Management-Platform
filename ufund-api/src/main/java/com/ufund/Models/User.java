/*
 * Filename: User.java
 * User object used to store username, id, and role type.
 * Used in application authentication and authorization functions.
 * @author Spencer Griebel
 */



package com.ufund.models;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {

    @JsonProperty private int userId;
    @JsonProperty private String username;
    @JsonProperty private int role;

    /** Empty User constructor used for JSON use */
    public User() {
    }

    /**
     * User constructor
     * @param userId ID of the user, used to link a user to a storage basket
     * @param Username Username of a user, used for login attempts
     * @param role Role of the user used for authorization. 1 = helper, and 2 = manager
     */
    public User(int UserId, String Username, int Role) {
        this.userId = UserId;
        this.username = Username;
        this.role = Role;
    }
    /**
     * Getter for the User object ID
     * @return Returns the ID of the user
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Setter for the User object ID
     * @param id
     */
    public void setUserId(int id){
        this.userId = id;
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
}
