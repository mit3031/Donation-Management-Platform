package com.ufund.service;

import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.ufund.api.UserController;
import com.ufund.dao.BasketDAO;
import com.ufund.dao.UserDAO;
import com.ufund.models.Basket;
import com.ufund.models.User;
import jakarta.servlet.http.HttpSession;

@Service
public class UserService {

    private UserDAO userDAO;
    private BasketDAO basketDAO;
    private static final Logger LOG = Logger.getLogger(UserService.class.getName());

    /**
     * Constructor for the UserService class
     * @param userDAO UserDAO object used to interact with the User data
     */
    public UserService(UserDAO userDAO, BasketDAO basketDAO) {
        this.userDAO = userDAO;
        this.basketDAO = basketDAO;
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
            }
            else{
                user = createUser(username, session);
                storeSession(user, session); //calls helper method which performs the session storage
            }
            return user;

        } catch (Exception e) {
            LOG.warning("User login failed: " + e.getMessage());
            return user;
        }
    }

    /**
     * Creates a new user and adds it to the User.txt file as well as creating the new user's basket
     * @Author Spencer Griebel
     * @param username Username for the new user to be added
     * @param session HttpSession object to store the user information
     * @return The new User object created
     */
    public User createUser(String username, HttpSession session) {
        User user = new User(userDAO.getNextID(), username, 1); //default role is helper
        userDAO.createUser(user);
        Basket newBasket = new Basket(user.getUserId());
        try{
            basketDAO.addBasket(newBasket); //create a new basket for the user
        }
        catch (Exception e){
            LOG.warning("error creating new basket" + e.getMessage());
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
