package com.ufund.DAOs;

import java.io.File;  // Import the File class
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

public class NeedDAO {
    //This will handle all database (in this case just files with text stored) interactions for needs. Impliments CRUD operations. I think we should store needs in a json format.

    public static String addNeed(){
        //add the need to the database
        Need testNeed  = new Need(null, 0, 0, 0, null);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // Convert object to JSON string
            String json = objectMapper.writeValueAsString(testNeed);
            System.out.println(json); 
            return json;

        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return e.getMessage();
        }

    }

    /**
     * 
     * @return
     */
    public static List<Need> getAllNeeds(){
        List<Need> needs = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            File myObj = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt");

            Scanner myReader = new Scanner(myObj);
            while(myReader.hasNextLine() ){
                String data = myReader.nextLine();
                Need readNeed = objectMapper.readValue(data, Need.class);
                needs.add(readNeed);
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

    public static Need getNeed(String searchTerm){
        List<Need> needs = getAllNeeds();
        for(Need current : needs){
            if(current.getName().equals(searchTerm)){
                return current;
            }
        }
        return null;
    }

    public static List<Need> searchNeeds(String searchTerm){
        List<Need> matches = new ArrayList<>();
        List<Need> needs = getAllNeeds();
        for(Need current : needs){
            if(current.getName().contains(searchTerm)){
                matches.add(current);
            }
        }
        return matches;
    }

    public static Boolean createNeed(Need newNeed){
        if(getNeed(newNeed.getName()) == null){
                try {
                    Writer output = new BufferedWriter(new FileWriter("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt", true));
                    ObjectMapper objectMapper = new ObjectMapper();
                    String needJson = objectMapper.writeValueAsString(newNeed);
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

    public static Boolean deleteNeed(String needName){
        if(getNeed(needName) != null){
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                File existing = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt");
                File updated = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/TempNeeds.txt");
            
                Writer output = new BufferedWriter(new FileWriter(updated)); // Overwrite mode
                Scanner myReader = new Scanner(existing);
            
                while (myReader.hasNextLine()) {
                    String data = myReader.nextLine();
                    Need readNeed = objectMapper.readValue(data, Need.class);
                    if (!readNeed.getName().equals(needName)) {
                        output.write(data + "\n");
                        System.out.println("appended");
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

    public static Boolean updateNeed(Need newNeed){
        if(getNeed(newNeed.getName()) != null){
            deleteNeed(newNeed.getName());
            createNeed(newNeed);
            return true;
        }else{
            return false;
        }
    }


    
}
