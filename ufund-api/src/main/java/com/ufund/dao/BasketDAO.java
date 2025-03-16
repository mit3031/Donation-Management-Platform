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
    private String needFileName = "data/Needs.txt";
    private String basketFileName = "data/Baskets.txt";
    private String tempBasketFileName = "data/TempBaskets.txt";
    private String tempNeedFileName = "data/TempNeeds.txt";
    private File needFile = new File(needFileName);
    private File basketFile = new File(basketFileName);
    private File tempBasketFile = new File(tempBasketFileName);
    private File tempNeedFile = new File(tempNeedFileName);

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
        //File basket = new File("data/Baskets.txt");
        Scanner read = new Scanner(basketFile);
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

    /**
     * Returns the amount of existing Baskets
     * @return number of existing Baskets
     * @throws IOException
     */
    public int getBasketCount() throws IOException{
        return getAllBaskets().size();
    }

    /**
     * Takes a helperID and attempts to locate that helper's basket.
     * @param helperID we want to find.
     * @return the corresponding Basket or an empty Basket if the helperID is not found.
     * @throws JsonProcessingException
     * @throws IOException
     */
    public Basket getBasket(int helperID) throws IOException{
        Basket empty = new Basket();
        //check that there is at least one basket and that the given basket exists

        // maybe create new basket here instead?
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
     * Returns an Integer List of all the Need IDs within a specified Basket.
     * @param helperID
     * @return Integer List of all Need IDs within a specified Basket.
     * @throws JsonProcessingException
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public List<Integer> getBasketNeedIDs(int helperID) throws IOException{
        return getBasket(helperID).getNeedIDs();
    }

    /**
     * Returns an Integer List of all the existing Need IDs
     * @return Integer List of all Need IDs
     * @throws IOException
     */
    public List<Integer> getAllNeedIDs() throws IOException{
        //set-up
        Scanner read = new Scanner(needFile);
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
        Scanner read = new Scanner(needFile);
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
        List<Integer> needCheck = new ArrayList<>();
        
        for(int ID : newNeedIDs){
            if(!needIDs.contains(ID)){
                return false;
            }
            if(needCheck.contains(ID)){
                return false;
            }
            needCheck.add(ID);
        }
        if(getBasket(newBasket.getHelperID())==null){ //check that Basket does not yet exist within Baskets.txt
            Writer output = new BufferedWriter(new FileWriter(basketFileName, true));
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
            BufferedWriter output = new BufferedWriter(new FileWriter(tempBasketFileName));// Overwrite mode
            Scanner myReader = new Scanner(basketFile);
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
            if (!basketFile.delete()) {
                System.err.println("Failed to delete Baskets.txt");
                return false;
            }
            //checks for errors in renaming TempBaskets.txt to Baskets.txt
            if (!tempBasketFile.renameTo(basketFile)) {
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
    public Boolean addBasketNeed(int helperID, int needID) throws IOException{
        //checks if Basket and Need is valid
        if(getAllHelperIDs().contains(helperID)&&(getNeed(needID)!=null)&&!(getBasket(helperID).getNeedIDs().contains(needID))){
            Basket basket = getBasket(helperID);
            List<Integer> needs = basket.getNeedIDs();
            needs.add(needID);
            basket.setNeedIDs(needs);
            deleteBasket(helperID);
            addBasket(basket);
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
    public Boolean removeBasketNeed(int helperID, int needID) throws IOException{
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
            deleteBasket(basket.getHelperID());
            basket.setNeedIDs(needs);
            addBasket(basket);
            return true;
        }
        return false;
    }


    public Boolean purchaseBasket(int helperID) throws IOException{
        if(getAllHelperIDs().contains(helperID)){
            List<Need> needs = getBasketNeeds(helperID);
            for(Need n : needs){
                if(getAllNeedIDs().contains(n.getNeedID())){
                    if(n.getQuantity()==1){
                        removeBasketNeed(helperID,n.getNeedID());
                        removeNeed(n);
                    }else{
                        removeBasketNeed(helperID,n.getNeedID());
                        updatePurchaseNeed(n);
                    }
                }
            }
            return true;
        }
        return false;
        // //check that there is at least one basket and that the given basket exists
        // if((getAllHelperIDs().size()==0)||!(getAllHelperIDs().contains(helperID))){
        //     return false;
        // }
        // //check that basket is not empty
        // if(getBasketNeedIDs(helperID).size()==0){
        //     return false;
        // }        
    }

    /**
     * Removes a purchased need from the cupboard.
     * @param Need object.
     * @return True if the removal was successful, otherwise False
     * @throws IOException
     * @author Maximillian K. Beale
     */
    public Boolean removeNeed(Need need) throws IOException{
        List<Integer> needIDs = getAllNeedIDs();
        if(needIDs.contains(need.getNeedID())){
           // File existing = new File("data/Needs.txt");
            //File updated = new File("data/TempNeeds.txt");
        
            BufferedWriter output = new BufferedWriter(new FileWriter(tempNeedFile));// Overwrite mode
            Scanner myReader = new Scanner(needFile);
        
            while (myReader.hasNextLine()) {
                String data = myReader.nextLine();
                if(data != ""){
                    Need readNeed = this.objectMapper.readValue(data, Need.class);
                    if (!readNeed.getName().equals(need.getName())) {
                        output.write("\n" + data);
                    }  
                }
            }
        
            myReader.close();
            output.close();
        
            if (!needFile.delete()) {
                System.err.println("Failed to delete Needs.txt");
                return false;
            }
        
            if (!tempNeedFile.renameTo(needFile)) {
                return false;
            }
        
            return true;
        }
        else{
            return false;
        }
   }

   /**
     * Creates a line in the Need.txt file representing the {@linkplain Need need} object passed
     * 
     * @param newNeed {@link Need need} object to create and add in file
     * 
     * @return True if line was created, False if the line already exists
     */
    public  Boolean createNeed(Need newNeed) throws IOException{
        if(getNeed(newNeed.getNeedID()) == null){
            Writer output = new BufferedWriter(new FileWriter(needFileName, true));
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

    public Boolean updatePurchaseNeed(Need need) throws IOException{
        //make sure Need exists
        if(getNeed(need.getNeedID())!=null){
            need.setQuantity(need.getQuantity()-1); //
            removeNeed(need);
            createNeed(need);
            return true;
        }else{
            return false;
        }       

    }
}
