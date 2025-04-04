package com.ufund.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.ufund.api.UserController;
import com.ufund.dao.BasketDAO;
import com.ufund.dao.UserDAO;
import com.ufund.models.Basket;
import com.ufund.models.User;
import jakarta.servlet.http.HttpSession;

@Service
public class SubscriptionService {

    private final UserDAO userDAO;
    private final Map<Integer, User> userMap = new ConcurrentHashMap<>();
    private static final Logger LOG = Logger.getLogger(SubscriptionService.class.getName());

    private static final double LESSON_SUBSCRIPTION_COST = 5.00;
    private static final double UPKEEP_SUBSCRIPTION_COST = 15.00;

    /**
     * Constructor for the SubscriptionService class
     * @param userDAO userDAO object used to interact with the User data
     */
    public SubscriptionService(UserDAO userDAO) {
        this.userDAO = userDAO;
        userDAO.getAllUsers().forEach(user -> userMap.put(user.getUserID(), user));
    }

    public String subscribeToLessons(int userId) {
        User user = userMap.get(userId);
        if (user == null) return "User not found";

        if (user.getBalance() < LESSON_SUBSCRIPTION_COST) return "Insufficient balance";

        user.setBalance(user.getBalance() - LESSON_SUBSCRIPTION_COST);// Immediate cost deduction
        user.setSubscribedToProgrammingLessons(true);
        userDAO.updateUser(user);// update
        return "Subscribed to Fund Programming Lessons";
    }

    public String subscribeToUpkeep(int userId) {
        User user = userMap.get(userId);
        if (user == null) return "User not found";

        if (user.getBalance() < UPKEEP_SUBSCRIPTION_COST) return "Insufficient balance";

        user.setBalance(user.getBalance() - UPKEEP_SUBSCRIPTION_COST);
        user.setSubscribedToUpkeep(true);
        userDAO.updateUser(user);// update
        return "Subscribed to Fund Upkeep";
    }

    public String unsubscribeFromLessons(int userId) {
        User user = userMap.get(userId);
        if (user == null) return "User not found";

        user.setSubscribedToProgrammingLessons(false);
        userDAO.updateUser(user);
        return "Unsubscribed from Fund Programming Lessons";
    }

    public String unsubscribeFromUpkeep(int userId) {
        User user = userMap.get(userId);
        if (user == null) return "User not found";

        user.setSubscribedToUpkeep(false);
        userDAO.updateUser(user);
        return "Unsubscribed from Fund Upkeep";
    }

    @Scheduled(cron = "0 0 0 1 * *")
    public void deductMonthlySubscriptions() {
        for (User user : userMap.values()) {
            double totalDeducted = 0;

            if (user.isSubscribedToProgrammingLessons()) {
                if (user.getBalance() >= LESSON_SUBSCRIPTION_COST) {
                    user.setBalance(user.getBalance() - LESSON_SUBSCRIPTION_COST);
                    totalDeducted += LESSON_SUBSCRIPTION_COST;
                } else {
                    user.setSubscribedToProgrammingLessons(false);
                }
            }

            if (user.isSubscribedToUpkeep()) {
                if (user.getBalance() >= UPKEEP_SUBSCRIPTION_COST) {
                    user.setBalance(user.getBalance() - UPKEEP_SUBSCRIPTION_COST);
                    totalDeducted += UPKEEP_SUBSCRIPTION_COST;
                } else {
                    user.setSubscribedToUpkeep(false);
                }
            }

            if (totalDeducted > 0) {
                userDAO.updateUser(user); // persist changes
            }
        }
    }
}