package com.ufund.dao;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.UserController;
import com.ufund.models.Need;
import com.ufund.models.User;

@Component
public class UserDAO {
    private ObjectMapper objectMapper;
    
    private String userFileName = "data/Users.txt";
    private String tempUserFileName = "data/TempUsers.txt";

    private File userFile = new File(userFileName);
    private File tempUserFile = new File(tempUserFileName);

    /**
     * Constructor for the UserDAO class
     */
    public UserDAO() {
        this.objectMapper = new ObjectMapper();
        userFileName = "data/Users.txt";
        tempUserFileName = "data/TempUsers.txt";
        userFile = new File(userFileName);
        tempUserFile = new File(tempUserFileName);
        //this.userFile = new File("data/Users.txt");
    }

    /**
     * Method used to get the next ID for a user to be created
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
                    if(readUser.getUserID() > max){
                        max = readUser.getUserID();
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


    // /**
    //  * Method to get a user from the Users.txt file 
    //  * @author Spencer Griebel
    //  * @param username Username to find in the file
    //  * @return User object if found, null otherwise
    //  * @throws FileNotFoundException Error thrown if the users file is cannot be found
    //  * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
    //  */
    // public User getUser(String username) throws FileNotFoundException, JsonProcessingException{
    //     try(Scanner myReader = new Scanner(userFile)){

    //         while(myReader.hasNextLine() ){ //Loops through every line in the file and compares the stored username to the passed username
    //             String data = myReader.nextLine();
    //             if(data != ""){
    //                 User readUser = this.objectMapper.readValue(data, User.class);
    //                 if(readUser.getUsername().equals(username)){
    //                     return readUser;
    //                 }  
    //             }
    //         }
    //     }
    //     return null;        
    // }
    
    /**
    * Returns a list of all users currently in the program
    * @param Nothing
    * @return A list of users
    * @Author Marvynn Talusan
    */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Scanner myReader = new Scanner(userFile)) {
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine().trim();
                if (!data.isEmpty()) {
                    User user = this.objectMapper.readValue(data, User.class);
                    users.add(user);
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading users: " + e.getMessage());
        }
        return users;
    }

    /**
     * Parses Users.txt file and returns an existing User's ID
     * @param String username
     * @return int UserID if username is valid, -1 if not found.
     * @throws FileNotFoundException
     * @throws JsonProcessingException
     */
    public int getUserID(String username) throws FileNotFoundException, JsonProcessingException{
        try(Scanner myReader = new Scanner(userFile)){

            while(myReader.hasNextLine() ){ //Loops through every line in the file and compares the stored username to the passed username
                String data = myReader.nextLine();
                if(data != ""){
                    User readUser = this.objectMapper.readValue(data, User.class);
                    if(readUser.getUsername().equals(username)){
                        return readUser.getUserID();
                    }  
                }
            }
        }
        return -1;
    }

    /**
     * Method to get a user from the Users.txt file 
     * @author Spencer Griebel
     * @author Maximillian K. Beale
     * @param int userID to find in the file
     * @return User object if found, null otherwise
     * @throws FileNotFoundException Error thrown if the users file is cannot be found
     * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
     */
    public User getUser(int userID) throws FileNotFoundException, JsonProcessingException{
        try(Scanner myReader = new Scanner(userFile)){

            while(myReader.hasNextLine() ){ //Loops through every line in the file and compares the stored username to the passed username
                String data = myReader.nextLine();
                if(data != ""){
                    User readUser = this.objectMapper.readValue(data, User.class);
                    if(readUser.getUserID()==userID){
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

    /**
     * Method that takes in an ID number and returns its username from the Users.txt file
     * @Author Marvynn Talusan
     * @param userID User number that will be searched in the file
     */

    public String getUsernameById(int userId) throws FileNotFoundException, JsonProcessingException {
        try (Scanner myReader = new Scanner(userFile)) {
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine().trim();
                if (!data.isEmpty()) {
                    User readUser = this.objectMapper.readValue(data, User.class);
                    if (readUser.getUserID() == userId) {
                        return readUser.getUsername();
                    }
                }
            }
        }
        return null;
    }

    //  /**
    //  * Method to get a user's balance from the Users.txt file 
    //  * @author Gurshaan Bassi
    //  * @param username Username to find in the file
    //  * @return User object if found, null otherwise
    //  * @throws FileNotFoundException Error thrown if the users file is cannot be found
    //  * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
    //  */
    // public Double getBalance(String username) throws FileNotFoundException, JsonProcessingException {
    //     User user = getUser(username);
    //     if (user != null) {
    //         return user.getBalance();
    //     }
    //     return null;
    // }

    /**
     * Method to get a user's balance from the Users.txt file 
     * @author Gurshaan Bassi
     * @author Maximillian K. Beale
     * @param int userID to find in the file
     * @return User object if found, null otherwise
     * @throws FileNotFoundException Error thrown if the users file is cannot be found
     * @throws JsonProcessingException Error thrown if there is an issue processing the JSON data
     */
    public Double getBalance(int userID) throws FileNotFoundException, JsonProcessingException {
        User user = getUser(userID);
        if (user != null) {
            return user.getBalance();
        }
        return null;
    }

    // /**
    //  * Delets a User entry from Users.txt
    //  * @param String username
    //  * @return true on success, false on fail
    //  * @throws FileNotFoundException
    //  * @throws IOException
    //  * @author Maximillian K. Beale
    //  */
    // public Boolean removeUser(String username) throws FileNotFoundException, IOException{
    //     if(getUser(username) != null){
    //         //set-up
            
    //         BufferedWriter output = new BufferedWriter(new FileWriter(tempUserFileName));// Overwrite mode
    //         Scanner myReader = new Scanner(userFile);
    //         //converts Json Bakset into Bakset object and compares the Helper IDs. On match, it omits line with Json Basket 
    //         while (myReader.hasNextLine()) {
    //             String data = myReader.nextLine();
    //             if(data != ""){
    //                 User readUser = this.objectMapper.readValue(data, User.class);
    //                 String readUsername = readUser.getUsername();
    //                 if (!(readUsername.equals(username))) {
    //                     output.write("\n" + data);
    //                 }  
    //             }
    //         }
    //         //close writers and readers
    //         myReader.close();
    //         output.close();
    //         //check for errors in deleting Baskets.txt
    //         if (!userFile.delete()) {
    //             System.err.println("Failed to delete Users.txt");
    //             return false;
    //         }
    //         //checks for errors in renaming TempBaskets.txt to Baskets.txt
    //         if (!tempUserFile.renameTo(userFile)) {
    //             return false;
    //         }
    //         return true;
    //     }
    //     else{
    //         return false;
    //     }
    // }

    /**
     * Delets a User entry from Users.txt
     * @param int userID
     * @return true on success, false on fail
     * @throws FileNotFoundException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Boolean removeUser(int userID) throws FileNotFoundException, IOException{
        if(getUser(userID) != null){
            //set-up
            
            BufferedWriter output = new BufferedWriter(new FileWriter(tempUserFileName));// Overwrite mode
            Scanner myReader = new Scanner(userFile);
            //converts Json Bakset into Bakset object and compares the Helper IDs. On match, it omits line with Json Basket 
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                if(data != ""){
                    User readUser = this.objectMapper.readValue(data, User.class);
                    int readUserID = readUser.getUserID();
                    if (!(readUserID==userID)) {
                        output.write("\n" + data);
                    }  
                }
            }
            //close writers and readers
            myReader.close();
            output.close();
            //check for errors in deleting Baskets.txt
            if (!userFile.delete()) {
                System.err.println("Failed to delete Users.txt");
                return false;
            }
            //checks for errors in renaming TempBaskets.txt to Baskets.txt
            if (!tempUserFile.renameTo(userFile)) {
                return false;
            }
            return true;
        }
        else{
            return false;
        }
    }

    // /**
    //  * Adds a given amount to a specified User's balance.
    //  * @param String username
    //  * @param double amount
    //  * @return true upon successful update, otherwise false
    //  * @throws FileNotFoundException
    //  * @throws JsonProcessingException
    //  * @author Maximillian K. Beale
    //  */
    //  public boolean addBalance(String username, double amount) throws FileNotFoundException, JsonProcessingException,IOException{
    //     if(username!=null && amount > 0){
    //         User user = getUser(username);
    //         if(user != null && user.getRole()==1){
    //             double balance = user.getBalance()+amount;
    //             user.setBalance(balance);
    //             removeUser(username);
    //             createUser(user);
    //             return true;
    //         }
    //     }
    //     return false;
    //  }

    /**
     * Adds a given amount to a specified User's balance.
     * @param int userID
     * @param double amount
     * @return true upon successful update, otherwise false
     * @throws FileNotFoundException
     * @throws JsonProcessingException
     * @author Maximillian K. Beale
     */
    public boolean addBalance(int userID, double amount) throws FileNotFoundException, JsonProcessingException,IOException{
        if(amount > 0){
            User user = getUser(userID);
            if(user != null && user.getRole()==1){
                double balance = user.getBalance()+amount;
                user.setBalance(balance);
                removeUser(userID);
                createUser(user);
                return true;
            }
        }
        return false;
     }

    //  /**
    //   * Subtracts a given amount from a specified User's balance.
    //   * @param String username
    //   * @param double amount
    //   * @return true upon successful deduction, otherwise false
    //   * @throws FileNotFoundException
    //   * @throws JsonProcessingException
    //   * @throws IOException
    //   * @author Maximillian K. Beale
    //   */
    //  public Boolean deductBalance(String username, double amount) throws FileNotFoundException, JsonProcessingException, IOException{
    //     if(username!=null && amount > 0){
    //         User user = getUser(username);
    //         if(user != null){
    //             double balance = user.getBalance()-amount;
    //             if(balance<0){
    //                 return false;
    //             }
    //             user.setBalance(balance);
    //             removeUser(username);
    //             createUser(user);
    //             return true;
    //         }
    //     }
    //     return false;
    //  }

    /**
     * Subtracts a given amount from a specified User's balance.
     * @param String username
     * @param double amount
     * @return true upon successful deduction, otherwise false
     * @throws FileNotFoundException
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Boolean deductBalance(int userID, double amount) throws FileNotFoundException, JsonProcessingException, IOException{
        if(amount > 0){
            User user = getUser(userID);
            if(user != null){
                double balance = user.getBalance()-amount;
                if(balance<0){
                    return false;
                }
                user.setBalance(balance);
                removeUser(userID);
                createUser(user);
                return true;
            }
        }
        return false;
    }
    
    /**
    * When a user's attributes is changed, call this function to update the changes to the txt file
    * @param User user object
    * @return boolean value if the update was successful or not
    * @Author Marvynn Talusan
    */
    public boolean updateUser(User updatedUser) {
        boolean updated = false;
        try (
            Scanner myReader = new Scanner(userFile);
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempUserFile))
        ) {
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine().trim();
                if (!data.isEmpty()) {
                    User currentUser = this.objectMapper.readValue(data, User.class);
                    if (currentUser.getUserID() == updatedUser.getUserID()) {
                        writer.write(this.objectMapper.writeValueAsString(updatedUser));
                        updated = true;
                    } else {
                        writer.write(data);
                    }
                    writer.newLine();
                }
            }

            writer.close();
            myReader.close();

            if (!userFile.delete()) {
                System.err.println("Failed to delete old Users.txt");
                return false;
            }
            if (!tempUserFile.renameTo(userFile)) {
                System.err.println("Failed to rename temp file to Users.txt");
                return false;
            }

        }catch (Exception e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        }
        return updated;
    }
    
}
