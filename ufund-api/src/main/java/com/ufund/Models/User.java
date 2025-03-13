/*
 * Filename: User.java
 * User object used to store username, id, and role type.
 * Used in application authentication and authorization functions.
 * @author Spencer Griebel
 */



package com.ufund.models;
import com.fasterxml.jackson.annotation.JsonProperty;

public class User {

    @JsonProperty private int UserId;
    @JsonProperty private String Username;
    @JsonProperty private int Role;

    /** Empty User constructor used for JSON use */
    public User() {
    }

    /**
     * User constructor
     * @param userId ID of the user, used to link a user to a storage basket
     * @param username Username of a user, used for login attempts
     * @param role Role of the user used for authorization. 1 = helper, and 2 = manager
     */
    public User(int userId, String username, int role) {
        this.UserId = userId;
        this.Username = username;
        this.Role = role;
    }
    /**
     * Getter for the User object ID
     * @return Returns the ID of the user
     */
    public int getUserId() {
        return UserId;
    }

    /**
     * Getter for the User object username
     * @return Returns the username of the user
     */
    public String getUsername() {
        return Username;
    }

    /**
     * Getter for the User object role
     * @return Returns the role of the user
     */
    public int getRole() {
        return Role;
    }
}
