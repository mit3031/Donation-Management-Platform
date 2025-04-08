package com.ufund.api;

import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.dao.UserDAO;
import com.ufund.models.RegisterRequest;
import com.ufund.models.User;
import com.ufund.service.UserService;
import com.ufund.service.SubscriptionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("auth")
public class UserController {

    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private UserService UserService;
    private final SubscriptionService subscriptionService;
    private UserDAO userDAO;

    /**
     * Constructor for UserController
     * @param userService UserService object used to provide behavior related to logging ing and authentication
     */
    public UserController(UserService userService, UserDAO userDAO,SubscriptionService subscriptionService){
        this.UserService = userService;
        this.userDAO = userDAO;
        this.subscriptionService = subscriptionService;
    }

    /**
     * Login method for user
     * @param username the username of the user login attempt
     * @param session the session object to store user information
     * @return true if login is successful, false if the login is unsuccessful
     */
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody String username, HttpSession session){
        username = username.split("=")[0];   //Used to isolate just the username from the request body
        LOG.info("User login attempt: " + username);
        User newuser = null; 
        try {
            if( (newuser = UserService.login(username, session)) != null){
                return new ResponseEntity<User>(newuser, HttpStatus.OK);
            }
        } catch (Exception e) {
            LOG.warning("User login failed: " + e.getMessage());
            return new ResponseEntity<>(newuser, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(newuser, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * * Register method for user
     * @Author: Spencer Griebel
     * @param request the request body containing the username and role of the user to be registered
     * @param session the session object to store user information
     * @return
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody RegisterRequest request, HttpSession session) {
        LOG.info("User registration attempt: " + request.getUsername());
        if(request.getUsername() == "") {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            User newUser = UserService.register(request.getUsername(), request.getRole(), session);
            if (newUser != null) {
                return ResponseEntity.ok(newUser);
            }
        } catch (Exception e) {
            LOG.warning("User registration failed: " + e.getMessage());
        }

        return ResponseEntity.badRequest().build();
    }

    /**
     * Retrieves the username of the currently logged-in user from the session.
     * @param session the session object containing user information
     * @return the username if present in the session, or an empty string with UNAUTHORIZED status if not
     */
    @GetMapping("/username")
    public ResponseEntity<String> getUsername(HttpSession session){
        if(session.getAttribute("Username") != null){
            return new ResponseEntity<>((String) session.getAttribute("Username"), HttpStatus.OK);
        }
        return new ResponseEntity<>("", HttpStatus.UNAUTHORIZED);
    }

    /**
     * Retrieves the role of the currently logged-in user from the session.
     * @param session the session object containing user information
     * @return the role as an integer if present in the session, or -1 with UNAUTHORIZED status if not
     */
    @GetMapping("/role")
    public ResponseEntity<Integer> getRole(HttpSession session){
        if(session.getAttribute("Role") != null){
            return new ResponseEntity<>((Integer) session.getAttribute("Role"), HttpStatus.OK);
        }
        return new ResponseEntity<>(-1, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Retrieves the user ID of the currently logged-in user from the session.
     * @param session the session object containing user information
     * @return the user ID as an integer if present in the session, or -1 with UNAUTHORIZED status if not
     */
     @GetMapping("/id")
    public ResponseEntity<Integer> getId(HttpSession session){
        if(session.getAttribute("UserId") != null){
            return new ResponseEntity<>((Integer) session.getAttribute("UserId"), HttpStatus.OK);
        }
        return new ResponseEntity<>(-1, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Logout method to end a user's session
     * @param session the session object to invalidate
     * @return Always returns true. Session.invalidate() does not return a value and will execute every time whether or not a user is logged in 
     */
    @GetMapping("/logout")
    public ResponseEntity<Boolean> logout(HttpSession session){
        session.invalidate();
        return new ResponseEntity<>(true, HttpStatus.OK);
    }

    /**
    * Retrieves the balance of the user object passed.
    * @param userid The userID of the user calling the function
    * @return Returns the updated balance an HTTP 200 OK if found; HTTP NOT_FOUND otherwise
    */
    @GetMapping("/balance/{userID}")
    public ResponseEntity<Double> getBalance(@PathVariable int userID){
        LOG.info("GET /auth/balance/" + userID);

        try {
            // see if given user exists
            User fileuser = userDAO.getUser(userID);
                if (fileuser != null) {
                    double fileuser_balance = fileuser.getBalance();
                    return new ResponseEntity<Double>(fileuser_balance, HttpStatus.OK);
                }
                return new ResponseEntity<Double>(HttpStatus.NOT_FOUND);
        } catch (Exception e){
            LOG.severe(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    /**
    * Retrieves the education subscription status of the User
    * @param userid The userID of the user calling the function
    * @return Returns a true/false and an HTTP 200 OK if found; HTTP NOT_FOUND otherwise
    */
    @GetMapping("/edu/{userID}")
    public ResponseEntity<Boolean> getEduStatus(@PathVariable int userID){
        LOG.info("GET /auth/edu/" + userID);

        try {
            // see if given user exists
            User fileuser = userDAO.getUser(userID);
                if (fileuser != null) {
                    boolean edu_status  = fileuser.isSubscribedToProgrammingLessons();
                    return new ResponseEntity<Boolean>(edu_status, HttpStatus.OK);
                }
                return new ResponseEntity<Boolean>(HttpStatus.NOT_FOUND);
        } catch (Exception e){
            LOG.severe(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    /**
    * Retrieves the upkeep subscription status of the User
    * @param userid The userID of the user calling the function
    * @return Returns a true/false and an HTTP 200 OK if found; HTTP NOT_FOUND otherwise
    */
    @GetMapping("/upkeep/{userID}")
    public ResponseEntity<Boolean> getUpkeepStatus(@PathVariable int userID){
        LOG.info("GET /auth/upkeep/" + userID);

        try {
            // see if given user exists
            User fileuser = userDAO.getUser(userID);
                if (fileuser != null) {
                    boolean upkeep_status  = fileuser.isSubscribedToUpkeep();
                    return new ResponseEntity<Boolean>(upkeep_status, HttpStatus.OK);
                }
                return new ResponseEntity<Boolean>(HttpStatus.NOT_FOUND);
        } catch (Exception e){
            LOG.severe(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
        
    /**
     * addBalance adds the given balance to the user. It trusts
     * the user in passing its own userID, but checks if the userID exists.
     * @param userID The userID of the user calling the function
     * @param amount The amount that the user wants to add to their balance
     * @return Boolean True or False if operation worked with accompanying HTTP OK or NOT_MODIFIED
     */
    @PostMapping("/add/{userID}")
    public ResponseEntity<Boolean> addBalance(@PathVariable int userID, @RequestBody Integer amount){
        LOG.info("POST /auth/add/" + userID);

        try{
            // see if the user exists
            User fileuser = userDAO.getUser(userID);
                if (fileuser != null) {
                    boolean success = userDAO.addBalance(userID,amount);
                    if(success){
                        return new ResponseEntity<>(true,HttpStatus.OK);
                    }else{
                        return new ResponseEntity<>(false,HttpStatus.NOT_MODIFIED);
                    }
                }
                
        } catch (Exception e){
            LOG.severe(e.getMessage());
            return new ResponseEntity<>(false,HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(false,HttpStatus.NOT_MODIFIED);
    }

    /**
     * deductBalance removes the given balance from the user. It trusts
     * the user in passing its own userID, but checks if the userID exists.
     * @param userID The userID of the user calling the function
     * @param amount The amount that the user wants to remove from their balance
     * @return Boolean True or False if operation worked with accompanying HTTP OK or NOT_MODIFIED
     */
    @PostMapping("/deduct/{userID}")
    public ResponseEntity<Boolean> deductBalance(@PathVariable int userID, @RequestBody Integer amount){
        LOG.info("POST /auth/deduct/" + userID);

        try{
            // check if user is real
            User fileuser = userDAO.getUser(userID);
            if (fileuser != null) {
                boolean success = userDAO.deductBalance(userID,amount);
                if(success){
                    return new ResponseEntity<>(true,HttpStatus.OK);
                }else{
                    return new ResponseEntity<>(false,HttpStatus.NOT_MODIFIED);
                }
            }

        } catch (Exception e){
            LOG.severe(e.getMessage());
            return new ResponseEntity<>(false,HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(false,HttpStatus.NOT_MODIFIED);
    }

    /**
     * Controller function that will take in a userID and make them subscribe to lessons, while also deducting an intial balance
     * @Author Marvynn Talusan
     * @param userId UserID that requests to subscribe
     * @return Result in the form of boolean and an accompanying HTTP status
     */
    @PostMapping("/{userId}/lessons/subscribe")
    public ResponseEntity<Boolean> subscribeToLessons(@PathVariable int userId) {
        try {
            String result = subscriptionService.subscribeToLessons(userId);
            LOG.info(result);
            switch (result) {
                case "Subscribed to Fund Programming Lessons":
                    return new ResponseEntity<>(true, HttpStatus.OK);
                case "User not found":
                    return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
                case "Insufficient balance":
                    return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
                case "Already subscribed to lessons":
                    return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
                default:
                    LOG.info("Unexpected error in unsubscribing");
                    return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            LOG.warning("Internal error: " + e.getMessage());
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Controller function that will take in a userID and make them subscribe to upkeep, while also deducting an intial balance
     * @Author Marvynn Talusan
     * @param userId UserID that requests to subscribe
     * @return Result in the form of boolean and an accompanying HTTP status
     */
    @PostMapping("/{userId}/upkeep/subscribe")
    public ResponseEntity<Boolean> subscribeToUpkeep(@PathVariable int userId) {
        try {
            String result = subscriptionService.subscribeToUpkeep(userId);
            LOG.info(result);
            switch (result) {
                case "Subscribed to Fund Upkeep":
                    return new ResponseEntity<>(true, HttpStatus.OK);
                case "User not found":
                    return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
                case "Insufficient balance":
                    return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
                case "Already subscribed to upkeep":
                    return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
                default:
                    LOG.info("Unexpected error in subscribing");
                    return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            LOG.warning("Internal error: " + e.getMessage());
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Controller function that will take in a userID and make the unsubscribe to lessons, by changing the boolean value in the user model
     * @Author Marvynn Talusan
     * @param UserID that requests to unsubscribe
     * @return Boolean representing the operations success or failure.
     */
    @PostMapping("/{userId}/lessons/unsubscribe")
    public ResponseEntity<Boolean> unsubscribeFromLessons(@PathVariable int userId) {
        try {
            String result = subscriptionService.unsubscribeFromLessons(userId);
            LOG.info(result);
            if (result.equals("Unsubscribed from Fund Programming Lessons")) {
                return new ResponseEntity<>(true, HttpStatus.OK);
            }
            if (result.equals("User not found")) {
                return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
            }

            if (result.equals("Already not subscribed to lessons")) { //User wasn't subscribed in the first place
                return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
            }
            
            // On unknown, returns false. The only case not tested is an exception
            // In this case, our code shouldn't be modified.
            return new ResponseEntity<>(false, HttpStatus.NOT_MODIFIED); 
        } catch (Exception e) {
            LOG.warning("Internal error: " + e.getMessage());
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Function that will take in a userID and make the unsubscribe to upkeep, by changing the boolean value in the user model
     * @Author Marvynn Talusan
     * @param UserID that requests to unsubscribe
     * @return Boolean representing the operations success or failure.
     */
    @PostMapping("/{userId}/upkeep/unsubscribe")
    public ResponseEntity<Boolean> unsubscribeFromUpkeep(@PathVariable int userId) {
        try {
            String result = subscriptionService.unsubscribeFromUpkeep(userId);
            LOG.info(result);
            if (result.equals("Unsubscribed from Fund Upkeep")) {
                return new ResponseEntity<>(true, HttpStatus.OK);
            }
            if (result.equals("User not found")) {
                return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
            }

            if (result.equals("Already not subscribed to upkeep")) { //User wasn't subscribed in the first place
                return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
            }

            // On unknown, returns false. The only case not tested is an exception
            // In this case, our code shouldn't be modified.
            return new ResponseEntity<>(false, HttpStatus.NOT_MODIFIED); 
        } catch (Exception e) {
            LOG.warning("Internal error: " + e.getMessage());
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
