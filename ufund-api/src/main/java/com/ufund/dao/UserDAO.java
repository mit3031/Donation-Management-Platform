package com.ufund.dao;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.logging.Logger;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.UserController;
import com.ufund.models.User;

@Component
public class UserDAO {
    private ObjectMapper objectMapper;
    private File userFile;

    /**
     * Constructor for the UserDAO class
     */
    public UserDAO() {
        this.objectMapper = new ObjectMapper();
        this.userFile = new File("data/Users.txt");
    }

    /**
     * Method to get a user from the Users.txt file 
     * @author Spencer Griebel
     * @param username Username to find in the file
     * @return User object if found, null otherwise
     * @throws FileNotFoundException Error thrown if the users file is cannot be found
     * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
     */
    public User getUser(String username) throws FileNotFoundException, JsonProcessingException{
        try(Scanner myReader = new Scanner(userFile)){

            while(myReader.hasNextLine() ){ //Loops through every line in the file and compares the stored username to the passed username
                String data = myReader.nextLine();
                if(data != ""){
                    User readUser = this.objectMapper.readValue(data, User.class);
                    if(readUser.getUsername().equals(username)){
                        return readUser;
                    }  
                }
            }
        }
        return null;        
    }

     /**
     * Method to get a user's balance from the Users.txt file 
     * @author Gurshaan Bassi
     * @param username Username to find in the file
     * @return User object if found, null otherwise
     * @throws FileNotFoundException Error thrown if the users file is cannot be found
     * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
     */
    public Double getBalanceForUser(String username) throws FileNotFoundException, JsonProcessingException {
        User user = getUser(username);
        if (user != null) {
            return user.getBalance();
        }
        return null;
    }
    
}
