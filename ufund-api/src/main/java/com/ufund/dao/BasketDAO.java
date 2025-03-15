package com.ufund.dao;

import java.io.File;  // Import the File class
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.Writer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.models.*;

@Component
public class BasketDAO {
    private ObjectMapper objectMapper;
    //files
    private File needList = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Needs.txt");
    private File basketList = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Baskets.txt");
    private File tempBasketList = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/TempBaskets.txt");

    public BasketDAO(){
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Displays all current Funding Baskets located in Baskets.txt
     * @return a list of Funding Baskets in Baskets.txt
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public List<Basket> getAllBaskets() throws IOException{
        //set-up
        List<Basket> baskets = new ArrayList<>();
        //File basket = new File("ufund-api/src/main/java/com/ufund/Models/FileStorage/Baskets.txt");
        Scanner read = new Scanner(basketList);
        //iterates through each line in Baskets.txt 
        //and converts valid lines into Basket objects
        while(read.hasNextLine()){
            String data = read.nextLine();
            if(data!=""){
                Basket readBasket = this.objectMapper.readValue(data,Basket.class);
                baskets.add(readBasket);
            }
        }
        read.close();
        return baskets;
    }

    public int getBasketCount() throws IOException{
        return getAllBaskets().size();
    }

    /**
     * Takes a helperID and attempts to locate that helper's basket.
     * @param helperID we want to find.
     * @return the corresponding Basket or null if the helperID is not found.
     * @throws JsonProcessingException
     * @throws IOException
     */
    public Basket getBasket(int helperID) throws IOException{
        //check that there is at least one basket and that the given basket exists
        if((getAllHelperIDs().size()==0)||!(getAllHelperIDs().contains(helperID))){
            return null;
        }
        List<Basket> baskets = getAllBaskets();
        //iterates through every valid line in Baskets.txt
        //and compares the helperIDs with the provided helperID
        for(Basket current:baskets){
            if(current.getHelperID()==helperID){
                return current;
            }
        }
        return null;
    }

    /**
     * Displays an Integer List of each existing Baskets' HelperID
     * @return Integer List of HelperIDs
     * @throws JsonMappingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public List<Integer> getAllHelperIDs() throws JsonMappingException,IOException{
        //set-up
        List<Integer> helperIDs = new ArrayList<Integer>();
        List<Basket> baskets = getAllBaskets();
        //aggregate all helperIDs
        for(Basket b : baskets){
            helperIDs.add(b.getHelperID());
        }
        return helperIDs;
    }

    /**
     * Get all Needs in Funding Basket.
     * Iterates through the Need IDs/ Names and pulls the full Need.
     * @param helperID of the basket containing the needs we wish to see.
     * @return a list of every need in the funding basket.
     * @throws JsonProcessingException
     * @author Maximillian K. Beale
     */
    public List<Need> getBasketNeeds(int helperID) throws IOException{
        List<Need> needs = new ArrayList<>();
        //check that there is at least one basket and that the given basket exists
        if((getAllHelperIDs().size()==0)||!(getAllHelperIDs().contains(helperID))){
            return needs;
        }
        //set-up
        List<Integer> basketNeeds = getBasket(helperID).getNeedIDs(); //String list of need names
        //iterate through String List, convert to Need object, and add to Need List
        for(Integer needID:basketNeeds){
            needs.add(getNeed(needID));
        }
        return needs;

    }

    /**
     * Returns a String List of all the Need IDs/ Names within a specified Basket.
     * @param helperID
     * @return String List of all Need IDs/ Names within a specified Basket.
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public List<Integer> getBasketNeedIDs(int helperID) throws IOException{
        return getBasket(helperID).getNeedIDs();
    }

    public List<Integer> getAllNeedIDs() throws IOException{
        //set-up
        Scanner read = new Scanner(needList);
        List<Integer> needIDs = new ArrayList<>();
        //iterate thru needs until we find the right one
        while(read.hasNextLine()){
            String data = read.nextLine();
            if(data!=""){
                Need needObj = this.objectMapper.readValue(data,Need.class);
                needIDs.add(needObj.getNeedID());
             }
        }
        read.close();
        return needIDs;
    }
    
    /**
     * Internal function used to convert Need IDs into Need Objects.
     * @param needID
     * @return Full Need Object of the specified Need ID
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Need getNeed(int needID) throws IOException{
        //set-up
        Scanner read = new Scanner(needList);
        //iterate thru needs until we find the right one
        while(read.hasNextLine()){
            String data = read.nextLine();
            if(data!=""){
                Need needObj = this.objectMapper.readValue(data,Need.class);
                if(needObj.getNeedID()==(needID)){
                    read.close();
                    return needObj;
                }
            }
        }
        //if the need does not exist, return null
        read.close();
        return null;
    }

    /**
     * Search thru all of the created baskets.
     * @param helperID
     * @return basket with the matching Helper ID, returns empty List if there are no matches.
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Basket searchBaskets(int helperID)throws IOException{
        //set-up
        List<Basket> baskets = getAllBaskets();
        //iterates thru every basket and adds baskets whose helperID matches into a Basket List
        for(Basket basket : baskets){
            if(basket.getHelperID() == helperID){
                return basket;
            }
        }
        return null;
    }

    /**
     * Search thru all needs within a given basket
     * @param helperID
     * @param searchTerm
     * @return a list of Need Objects pertaining to the search, returns empty List if there are no matches.
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public List<Need> searchNeeds(int helperID, String searchTerm) throws IOException, NullPointerException{
        List<Need> needs = new ArrayList<Need>();
        //check that there is at least one basket and that the given basket exists
        if((getAllHelperIDs().size()==0)||!(getAllHelperIDs().contains(helperID))){
            return needs;
        }
        //set-up
        try{
            needs = getBasketNeeds(helperID);
        }catch (NullPointerException e){
            return needs;
        }
        List<Need> search = new ArrayList<>();
        //check for empty search
        if(searchTerm==""){
            return needs;
        }
        //iterate thru every need within specified basket 
        //and adds needs whose Need ID matches the search criteria into list
        for(Need need : needs){
            if(need.getName().contains(searchTerm)){
                search.add(need);
            }
        }
        return search;
    }

    /**
     * Creates a basket.
     * @param newBasket
     * @return True if the creation was successful, otherwise False
     * @throws IOException
     * @author Maximillian K. Beale
     * @author
     */
    public Boolean addBasket(Basket newBasket) throws IOException{
        //check that the Need is valid
        List<Integer> newNeedIDs = newBasket.getNeedIDs();
        List<Integer> needIDs = getAllNeedIDs();
        for(int ID : newNeedIDs){
            if(!needIDs.contains(ID)){
                return false;
            }
        }
        if(getBasket(newBasket.getHelperID())==null){ //check that Basket does not yet exist within Baskets.txt
            Writer output = new BufferedWriter(new FileWriter(basketList, true));
            String basketJson = this.objectMapper.writeValueAsString(newBasket);
            output.append("\n");
            output.append(basketJson);
            output.close();
            return true;
        }
        return false;
    }
    
    /**
     * Deletes the line in the Baskets.txt file where the name of the {@linkplain Basket basket} matches the passed name
     * @param helperID
     * @return True if the the basket was deleted, otherwise False
     * @throws IOException
     * @author Maximillian K. Beale
     * @author
     */
    public Boolean deleteBasket(int helperID) throws IOException{
        if(getBasket(helperID) != null){
            //set-up
            BufferedWriter output = new BufferedWriter(new FileWriter(tempBasketList));// Overwrite mode
            Scanner myReader = new Scanner(basketList);
            //converts Json Bakset into Bakset object and compares the Helper IDs. On match, it omits line with Json Basket 
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                if(data != ""){
                    Basket readNeed = this.objectMapper.readValue(data, Basket.class);
                    if (readNeed.getHelperID()!=helperID) {
                        output.write("\n" + data);
                    }  
                }
            }
            //close writers and readers
            myReader.close();
            output.close();
            //check for errors in deleting Baskets.txt
            if (!basketList.delete()) {
                System.err.println("Failed to delete Baskets.txt");
                return false;
            }
            //checks for errors in renaming TempBaskets.txt to Baskets.txt
            if (!tempBasketList.renameTo(basketList)) {
                return false;
            }
            return true;
        }
        else{
            return false;
        }
    }
    
    /**
     * Adds a need into an existing basket.
     * @param helperID
     * @param needID
     * @return True if the addition was successful, otherwise False
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Boolean addNeed(int helperID, int needID) throws IOException{
        //checks if Basket and Need is valid
        if(getAllHelperIDs().contains(helperID)&&(getNeed(needID)!=null)){
            Basket basket = getBasket(helperID);
            List<Integer> needs = basket.getNeedIDs();
            needs.add(needID);
            basket.setNeedIDs(needs);
            return true;
        }
        return false;
    }

    /**
     * Removes a need from an existing basket.
     * @param helperID
     * @param needID
     * @return True if the removal was successful, otherwise False
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Boolean removeNeed(int helperID, int needID) throws IOException{
        //check that there is at least one basket and that the given basket exists
        if((getAllHelperIDs().size()==0)||!(getAllHelperIDs().contains(helperID))){
            return false;
        }
        Basket basket = getBasket(helperID);
        List<Integer> needs = basket.getNeedIDs();
        //check if need is in basket
        if(!needs.contains(needID)){
            return false;
        }
        if(!needs.isEmpty()){ //make sure there is at least one need in the basket
            needs.remove(needs.indexOf(needID));
            basket.setNeedIDs(needs);
            return true;
        }
        return false;
    }

    
    //public Boolean updateNeed(int helperID)
}
