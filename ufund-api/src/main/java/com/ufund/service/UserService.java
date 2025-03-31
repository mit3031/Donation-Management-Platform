package com.ufund.service;

import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.ufund.api.UserController;
import com.ufund.dao.UserDAO;
import com.ufund.models.User;
import jakarta.servlet.http.HttpSession;

@Service
public class UserService {

    private UserDAO userDAO;
    private static final Logger LOG = Logger.getLogger(UserService.class.getName());

    /**
     * Constructor for the UserService class
     * @param userDAO UserDAO object used to interact with the User data
     */
    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }  

    /**
     * Method to login a user
     * @param username Username of the user to login
     * @param session HttpSession object to store the user information
     * @return A user object, containing the user properties if not null
     */
    public User login(String username, HttpSession session){ 
        User user = null;
        try {
            int userID = userDAO.getUserID(username);
            user = userDAO.getUser(userID);
            if(user != null){
                storeSession(user, session); //calls helper method which performs the session storage
                LOG.info("User login successful: " + user.getUsername());
                return user;
            }
        } catch (Exception e) {
            LOG.warning("User login failed: " + e.getMessage());
            return user;
        }
        return user;
    }

    /**
     * Method to store an authenticated users information in browser session
     * @param user User object to store in the session
     * @param session HttpSession object to store the user information
     */
    private void storeSession(User user, HttpSession session){
        session.setAttribute("Username", user.getUsername());
        session.setAttribute("Role", user.getRole());
        session.setAttribute("UserID", user.getUserID());
    }

    
}
