package com.ufund.dao;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.UserController;
import com.ufund.models.Need;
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
     * Method used to ge t the next ID for a user to be created
     * @Author Spencer Griebel
     * @return Returns the next ID to be used for a user
     */
    public int getNextID(){
        try{
            int max = 0;
            File myObj = new File("data/Users.txt");
            Scanner myReader = new Scanner(myObj);
            while(myReader.hasNextLine() ){
                String data = myReader.nextLine();
                if(data != ""){
                    User readUser = this.objectMapper.readValue(data, User.class);
                    if(readUser.getUserId() > max){
                        max = readUser.getUserId();
                    }
                }
            }
            myReader.close();
            return max + 1;
        }
        catch(Exception e){
            return 0;
        }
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
     * Method to create a new user and add it to the Users.txt file
     * @Author Spencer Griebel
     * @param user User object to be added to the file
     */
    public void createUser(User user){
        try{
            String jsonString = this.objectMapper.writeValueAsString(user); //converts the user object to a JSON string
            Writer output = new BufferedWriter(new FileWriter("data/Users.txt", true));
            output.append("\n");
            output.append(jsonString);
            output.close();  

        }
        catch(Exception e){
            System.out.println(e.getMessage());
        }
    }
    
}
