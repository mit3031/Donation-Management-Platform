package com.ufund.dao;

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
import com.ufund.models.*;

@Component
public class NeedDAO {
    // This will handle all database (in this case just files with text stored) interactions for needs.
    // Impliments CRUD operations. I think we should store needs in a json format.

    private ObjectMapper objectMapper;

    public NeedDAO(){
        this.objectMapper = new ObjectMapper();
    }

    private int getNextID(){
        try{
            List<Need> needs = getNeeds("");
            int max = 0;
            for(Need current : needs){
                if(current.needID > max){
                    max = current.needID;
                }
            }
            return max + 1;
        }
        catch(Exception e){
            return 0;
        }
    }

    /**
     * Gets a single {@linkplain Need need} with the name passed as argument
     * 
     * @param searchTerm String representing the name of the {@link Need need} to be found
     * 
     * @return {@link Need need} object with name matching the input
     */
    public  Need getNeed(String searchTerm) throws JsonProcessingException, FileNotFoundException{
        List<Need> needs = getNeeds("");
        for(Need current : needs){
            if(current.getName().equals(searchTerm)){
                return current;
            }
        }
        // needs is an array, i cannot return the array
        // when it doesnt have the value, so we must make a
        // new need that is empty and retrun that
        return null;
    }

    /**
     * Gets a single {@linkplain Need need} with the id passed as argument
     * 
     * @param id integer representing the id of the {@link Need need} to be found
     * 
     * @return {@link Need need} object with name matching the input
     */
    public  Need getNeedfromID(int id) throws JsonProcessingException, FileNotFoundException{
        List<Need> needs = getNeeds("");
        for(Need current : needs){
            if(current.getNeedID() == (id)){
                return current;
            }
        }

        return null;
    }

    /**
     * getNeeds searches for any {@linkplain Need need} that contains the 
     * specified search term in their name. If no search term is given, 
     * the entire list of needs is given. 
     *
     * @param searchTerm the term to search for within the names of any {@link Need need}
     * 
     * @return a {@link Need need} list whose names contain the search term or all needs
     */
    public  List<Need> getNeeds(String searchTerm) throws JsonProcessingException, FileNotFoundException{
        List<Need> matches = new ArrayList<>();
        List<Need> needs = new ArrayList<>();
        File myObj = new File("data/Needs.txt");

        Scanner myReader = new Scanner(myObj);
        while(myReader.hasNextLine() ){
            String data = myReader.nextLine();
            if(data != ""){
                Need readNeed = this.objectMapper.readValue(data, Need.class);
                needs.add(readNeed);
            }
        }
        myReader.close();

        // safe way to process an empty string
        // should return all needs
        if (searchTerm == "") {
            return needs;
        }

        for(Need current : needs){
            if(current.getName().contains(searchTerm)){
                matches.add(current);
            }
        }
        return matches;
    }

    /**
     * Creates a line in the Need.txt file representing the {@linkplain Need need} object passed
     * 
     * @param newNeed {@link Need need} object to create and add in file
     * 
     * @return True if line was created, False if the line already exists
     */
    public  Boolean createNeed(Need newNeed) throws IOException{
        newNeed.setNeedID(this.getNextID());
        if(getNeed(newNeed.getName()) == null){
            Writer output = new BufferedWriter(new FileWriter("data/Needs.txt", true));
            String needJson = this.objectMapper.writeValueAsString(newNeed);

            output.append("\n");
            output.append(needJson);
            output.close();  

            return true;
        }
        else{
            return false;
        }
    }

    /**
     * Deletes the line in the Needs.txt file where the
     * name of the {@linkplain Need need} matches the passed name
     * 
     * @param needName The string representing the name of the 
     * {@link Need need} object that one would like to delete
     * 
     * @return True if the item was deleted, 
     * false if the item didn't exist and was not deleted
     */
    public synchronized Boolean deleteNeed(String needName)throws IOException{
        if(getNeed(needName) != null){
            File existing = new File("data/Needs.txt");
            File updated = new File("data/TempNeeds.txt");
        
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
                return false;
            }
        
            return true;
        }
        else{
            return false;
        }

    }

    /**
     * deleteNeedwithID the line in the Needs.txt file where the id
     * of the {@linkplain Need need} matches the passed id
     * 
     * @param id The integer representing the id of the 
     * {@link Need need} object that one would like to delete
     * 
     * @return True if the item was deleted, false if the item didn't exist and was not deleted
     */
    public synchronized Boolean deleteNeedwithID(int id)throws IOException{
        if(getNeedfromID(id) != null){
            File existing = new File("data/Needs.txt");
            File updated = new File("data/TempNeeds.txt");
        
            BufferedWriter output = new BufferedWriter(new FileWriter(updated));// Overwrite mode
            Scanner myReader = new Scanner(existing);
        
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                if(data != ""){
                    Need readNeed = this.objectMapper.readValue(data, Need.class);
                    if (readNeed.getNeedID() != id) {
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
                return false;
            }
        
            return true;
        }
        else{
            return false;
        }

    }

    /**
     * Updates an existing {@linkplain Need need} in the Needs.txt file
     * with the information passed as a {@linkplain Need need} object argument
     * 
     * @param newNeed {@link Need need} object representing 
     * the new desired state of the {@link Need need} object
     * 
     * @return True if the object was changed, false if the object doesnt exist already
     */
    public synchronized Boolean updateNeed(Need newNeed) throws IOException{
        if(getNeedfromID(newNeed.getNeedID()) != null){
            deleteNeedwithID(newNeed.getNeedID());
            createNeed(newNeed);
            return true;
        }else{
            return false;
        }
    }


    
}
