package com.ufund.models;
/**
 * RegisterRequest class is used to represent the request body for user registration.
 * It contains the username and role of the user to be registered.
 */
 public class RegisterRequest {
    private String username;
    private int role;

    public RegisterRequest() {
    }
    public RegisterRequest(String username, int role) {
        this.username = username;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }
    public int getRole() {
        return role;
    }
}
 
