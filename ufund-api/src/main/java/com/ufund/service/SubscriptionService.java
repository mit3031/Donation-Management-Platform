package com.ufund.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.ufund.api.UserController;
import com.ufund.dao.UserDAO;
import com.ufund.models.User;
import jakarta.servlet.http.HttpSession;

@Service
public class SubscriptionService {

    private static final Logger LOG = Logger.getLogger(SubscriptionService.class.getName());

    private final UserDAO userDAO;
    private final Map<Integer, User> userMap = new ConcurrentHashMap<>();

    private static final double LESSON_SUBSCRIPTION_COST = 5.00;
    private static final double UPKEEP_SUBSCRIPTION_COST = 20.00;

    /**
     * Constructor for the SubscriptionService class
     * @param userDAO userDAO object used to interact with the User data
     */
    public SubscriptionService(UserDAO userDAO) {
        this.userDAO = userDAO;
        try {
            List<User> users = userDAO.getAllUsers(); //get all users
            users.forEach(user -> userMap.put(user.getUserID(), user)); // put all users on the map
        } catch (Exception e) {
            LOG.severe("Failed to initialize user map: " + e.getMessage());
        }
    }

    /**
     * updateUserMap is a private helper function for all functions
     * that need the current user balance.
     * Our constructor only takes the initial state of the Helper,
     * so when they add/lose balance due to any other means,
     * it cannot be tracked. Therefore, we have our userMap get updated.
     */
    private void updateUserMap() {
        // reset usermap each time
        // user's balance can change for other reasons
        try {
            List<User> users = userDAO.getAllUsers(); //get all users
            users.forEach(user -> userMap.put(user.getUserID(), user)); // put all users on the map
        } catch (Exception e) {
            LOG.severe("Failed to initialize user map: " + e.getMessage());
        }
    }

    /**
     * Function that will take in a userID and make the subscribe to lessons, while also deducting an intial balance
     * @Author Marvynn Talusan
     * @param UserID that requests to subscribe
     * @return Result in the form of string
     */
    public String subscribeToLessons(int userId) {

        updateUserMap();

        LOG.info("Attempting to subscribe user " + userId + " to lessons");
        User user = userMap.get(userId);

        // 1. Checks if User exits
        if (user == null) {
            LOG.warning("User " + userId + " not found");
            return "User not found";
        }

        //2. User is alredy Subscribed
        if (user.isSubscribedToProgrammingLessons()) {
            LOG.warning("User " + userId + " already subscribed to lessons");
            return "Already subscribed to lessons";
        }

        // 3. User does not have the necessary fund
        if (user.getBalance() < LESSON_SUBSCRIPTION_COST) {
            LOG.warning("Insufficient balance (" + user.getBalance() + ") for user " + userId + " to subscribe to lessons");
            return "Insufficient balance";
        }

        //4. User has a valid action to subscribe now
        try {
            user.setBalance(user.getBalance() - LESSON_SUBSCRIPTION_COST);
            user.setSubscribedToProgrammingLessons(true);
            userDAO.updateUser(user);

            LOG.info("Successfully subscribed user " + userId + " to lessons. New balance: " + user.getBalance());
            return "Subscribed to Fund Programming Lessons";
        } catch (Exception e) {
            LOG.severe("Failed to subscribe user " + userId + " to lessons: " + e.getMessage());
            return "Subscription failed";
        }
    }

    /**
     * Function that will take in a userID and make the subscribe to upkeep, while also deducting an intial balance
     * @Author Marvynn Talusan
     * @param UserID that requests to subscribe
     * @return Result in the form of string
     */
    public String subscribeToUpkeep(int userId) {

        updateUserMap();

        LOG.info("Attempting to subscribe user " + userId + " to upkeep");
        User user = userMap.get(userId);

        //1. Checks if user exists
        if (user == null) {
            LOG.warning("User " + userId + " not found for upkeep subscription");
            return "User not found";
        }

        //2. User is alredy Subscribed
        if (user.isSubscribedToUpkeep()) {
            LOG.warning("User " + userId + " already subscribed to upkeep");
            return "Already subscribed to upkeep";
        }

        //3. User does not have the necessary fund
        if (user.getBalance() < UPKEEP_SUBSCRIPTION_COST) {
            LOG.warning("Insufficient balance (" + user.getBalance() + ") for user " + userId + " to subscribe to upkeep");
            return "Insufficient balance";
        }

        //4. User has a valid action to subscribe now
        try {
            user.setBalance(user.getBalance() - UPKEEP_SUBSCRIPTION_COST);
            user.setSubscribedToUpkeep(true);
            userDAO.updateUser(user);

            LOG.info("Successfully subscribed user " + userId + " to upkeep. New balance: " + user.getBalance());
            return "Subscribed to Fund Upkeep";
        } catch (Exception e) {
            LOG.severe("Failed to subscribe user " + userId + " to upkeep: " + e.getMessage());
            return "Subscription failed";
        }
    }

    /**
     * Function that will take in a userID and make the unsubscribe to lessons, by changing the boolean value in the user model
     * @Author Marvynn Talusan
     * @param UserID that requests to unsubscribe
     * @return Result in the form of string
     */
    public String unsubscribeFromLessons(int userId) {
        
        LOG.info("Attempting to unsubscribe user " + userId + " from lessons");
        User user = userMap.get(userId);

        // Check if User exists
        if (user == null) {
            LOG.warning("User " + userId + " not found for lesson unsubscription");
            return "User not found";
        }

        // Already unsubscribed to lessons
        if (!user.isSubscribedToProgrammingLessons()) {
            LOG.warning("User " + userId + " was not subscribed to lessons");
            return "Already not subscribed to lessons";
        }

        // If so, set the lesson bool value to false and update the new user info 
        try {
            user.setSubscribedToProgrammingLessons(false);
            userDAO.updateUser(user);
            LOG.info("Successfully unsubscribed user " + userId + " from lessons");
            return "Unsubscribed from Fund Programming Lessons";
        } catch (Exception e) {
            LOG.severe("Failed to unsubscribe user " + userId + " from lessons: " + e.getMessage());
            return "Unsubscription failed";
        }
    }

    /**
     * Function that will take in a userID and make the unsubscribe to upkeep, by changing the boolean value in the user model
     * @Author Marvynn Talusan
     * @param UserID that requests to unsubscribe
     * @return Result in the form of string
     */
    public String unsubscribeFromUpkeep(int userId) {
        LOG.info("Attempting to unsubscribe user " + userId + " from upkeep");
        User user = userMap.get(userId);

        // Check if User exists
        if (user == null) {
            LOG.warning("User " + userId + " not found for upkeep unsubscription");
            return "User not found";
        }

        // Already unsubscribed to upkeep
        if (!user.isSubscribedToUpkeep()) {
            LOG.warning("User " + userId + " was not subscribed to upkeep");
            return "Already not subscribed to upkeep";
        }

        // If so, set the upkeep bool value to false and update the new user info 
        try {
            user.setSubscribedToUpkeep(false);
            userDAO.updateUser(user);
            LOG.info("Successfully unsubscribed user " + userId + " from upkeep");
            return "Unsubscribed from Fund Upkeep";
        } catch (Exception e) {
            LOG.severe("Failed to unsubscribe user " + userId + " from upkeep: " + e.getMessage());
            return "Unsubscription failed";
        }
    }

    /**
     * This function is in charge of scheduling the payments for subscription. It checks every user if they're subscribed to lessons or upkeep. If they're subscribed
     * to them, we deduce the user balance by the hardcoded prices of each subscription
     * @Author Marvynn Talusan
     * @param Nothing
     * @return void
     */
    @Scheduled(fixedRate = 7000) // Every 7 seconds
    public void deductSubscriptions() {

        updateUserMap();

        LOG.info("Starting subscription deductions for " + userMap.size() + " users");
        int successCount = 0;
        int failCount = 0;
        int unsubscribedDueToFunds = 0;

        for (User user : userMap.values()) {
            double totalDeducted = 0;
            boolean needsUpdate = false; // Boolean that checks if we changed changed anything in user

            try {
                if (user.isSubscribedToProgrammingLessons()) {
                    if (user.getBalance() >= LESSON_SUBSCRIPTION_COST) { //User has enough money to keep subscribing to lessons
                        user.setBalance(user.getBalance() - LESSON_SUBSCRIPTION_COST);
                        totalDeducted += LESSON_SUBSCRIPTION_COST;
                        needsUpdate = true;
                        LOG.fine("Deducted " + LESSON_SUBSCRIPTION_COST + " for lessons from user " + user.getUserID());

                    } else { //User does not have enough money to keep subscribing to lessons
                        user.setSubscribedToProgrammingLessons(false);
                        needsUpdate = true;
                        unsubscribedDueToFunds++;
                        LOG.warning("Unsubscribed user " + user.getUserID() + " from lessons due to insufficient funds");
                    }
                }

                if (user.isSubscribedToUpkeep()) {
                    if (user.getBalance() >= UPKEEP_SUBSCRIPTION_COST) { //User has enough money to keep subscribing to upkeep
                        user.setBalance(user.getBalance() - UPKEEP_SUBSCRIPTION_COST);
                        totalDeducted += UPKEEP_SUBSCRIPTION_COST;
                        needsUpdate = true;
                        LOG.fine("Deducted " + UPKEEP_SUBSCRIPTION_COST + " for upkeep from user " + user.getUserID());

                    } else { //User does not have enough money to keep subscribing to upkeep
                        user.setSubscribedToUpkeep(false);
                        needsUpdate = true;
                        unsubscribedDueToFunds++;
                        LOG.warning("Unsubscribed user " + user.getUserID() + " from upkeep due to insufficient funds");
                    }
                }

                if (needsUpdate) { // If we changed somethign in user, we have to update it 
                    userDAO.updateUser(user);
                    if (totalDeducted > 0) {
                        successCount++;
                        LOG.info("Successfully processed subscription deductions for user " + user.getUserID() + 
                                ". Total deducted: " + totalDeducted + ". New balance: " + user.getBalance());
                    }
                }
            } catch (Exception e) {
                failCount++;
                LOG.severe("Failed to process subscription deductions for user " + user.getUserID() + ": " + e.getMessage());
            }
        }
        // Log all the info we have on all the users
        LOG.info("Subscription deductions completed. " + 
                "Success: " + successCount + ", " +
                "Failures: " + failCount + ", " +
                "Unsubscribed due to funds: " + unsubscribedDueToFunds);
    }
}