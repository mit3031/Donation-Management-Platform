package com.ufund.DAOs;

import java.io.File;  // Import the File class
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.Writer;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.ufund.Models.*;

@Component
public class NeedDAO {
    //This will handle all database (in this case just files with text stored) interactions for needs. Impliments CRUD operations. I think we should store needs in a json format.

    private ObjectMapper objectMapper;

    public NeedDAO(){
        this.objectMapper = new ObjectMapper();

    }

    /**
     * Gets all needs in the Needs.txt file
     * 
     * @return a list of every Need object created from the listings in the Need.txt file
     */
    public  List<Need> getAllNeeds(){
        List<Need> needs = new ArrayList<>();
        try {

            File myObj = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt");

            Scanner myReader = new Scanner(myObj);
            while(myReader.hasNextLine() ){
                String data = myReader.nextLine();
                if(data != ""){
                     Need readNeed = this.objectMapper.readValue(data, Need.class);
                    needs.add(readNeed);
                }
            }
            myReader.close();
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return needs;
    }

    /**
     * Gets a single need with the name passed as argument
     * 
     * @param searchTerm String representing the name of the Need to be found
     * @return Need object with name matching the input
     */
    public  Need getNeed(String searchTerm){
        List<Need> needs = getAllNeeds();
        for(Need current : needs){
            if(current.getName().equals(searchTerm)){
                return current;
            }
        }
        return null;
    }

    /**
     * Searches for needs that contain the specified search term in their name.
     *
     * @param searchTerm the term to search for within the names of needs
     * @return a list of needs whose names contain the search term
     */
    public  List<Need> searchNeeds(String searchTerm){
        List<Need> matches = new ArrayList<>();
        List<Need> needs = getAllNeeds();
        for(Need current : needs){
            if(current.getName().contains(searchTerm)){
                matches.add(current);
            }
        }
        return matches;
    }
    /**
     * Creates a line in the Need.txt file representing the Need object passed
     * 
     * @param newNeed Need object to create and add in file
     * @return True if line was created, False if the line already exists
     */
    public  Boolean createNeed(Need newNeed){
        if(getNeed(newNeed.getName()) == null){
                try {
                    Writer output = new BufferedWriter(new FileWriter("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt", true));
                    String needJson = this.objectMapper.writeValueAsString(newNeed);
                    output.append("\n");
                    output.append(needJson);
                    output.close();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            return true;
        }
        else{
            return false;
        }
    }

    /**
     * Deletes the line in the Needs.txt file where the name of the Need matches the passed name
     * 
     * @param needName The string representing the name of the Need object that one would like to delete
     * @return True if the item was deleted, false if the item didnt exist and was not deleted
     */
    public  Boolean deleteNeed(String needName){
        if(getNeed(needName) != null){
            try {
                File existing = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt");
                File updated = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/TempNeeds.txt");
            
                BufferedWriter output = new BufferedWriter(new FileWriter(updated));// Overwrite mode
                Scanner myReader = new Scanner(existing);
            
                while (myReader.hasNextLine()) {
                    String data = myReader.nextLine();
                    if(data != ""){
                        Need readNeed = this.objectMapper.readValue(data, Need.class);
                        if (!readNeed.getName().equals(needName)) {
                            output.write("\n" + data);
                        }  
                    }
                }
            
                myReader.close();
                output.close();
            
                if (!existing.delete()) {
                    System.err.println("Failed to delete Needs.txt");
                    return false;
                }
            
                if (!updated.renameTo(existing)) {
                    System.err.println("Failed to rename TempNeeds.txt to Needs.txt");
                    return false;
                }
            
                return true;
            
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
    
        }
        else{
            return false;
        }

    }
    /**
     * Updates an existing Need in the Needs.txt file with the information passed as a Need object argument
     * 
     * @param newNeed Need object representing the new desired state of the Need object
     * @return True if the object was changed, false if the object doesnt exist already
     */
    public  Boolean updateNeed(Need newNeed){
        if(getNeed(newNeed.getName()) != null){
            deleteNeed(newNeed.getName());
            createNeed(newNeed);
            return true;
        }else{
            return false;
        }
    }


    
}
