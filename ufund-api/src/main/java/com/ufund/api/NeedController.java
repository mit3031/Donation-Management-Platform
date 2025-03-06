package com.ufund.api;
import com.ufund.dao.*;
import com.ufund.models.Need;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.ufund.dao.NeedDAO;
import com.ufund.models.Need;


@RestController
@RequestMapping("needs")
public class NeedController {
    //Here will be the routing class for endpoints related to needs. Should take in user input, 
    //validate that all fields necessary and send it to the necessary class to execute the actual function.
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    private NeedDAO needDAO;
    
    /**
     * Constructor for NeedController. 
     * Spring framework automatically injects the required {@linkplain NeedDAO needDAO} object.
     * 
     * @param needDAO {@link NeedDAO needDao} object that's 
     * passed to the controller in order to handle file input
     */
    public NeedController(NeedDAO needDAO){
        this.needDAO = needDAO;
    }
    
    /**
     * Returns the full list of every {@linkplain Need need} in the system
     * 
     * @return Response entity object containing a list of every 
     * {@link Need need} object in the system or an empty list if there are none
     */
    // TODO: GETALLNEEDS HANDLES ALL SEARCHING!
    @GetMapping("")
    public ResponseEntity<List<Need>> getAllNeeds() {
        LOG.info(" GET /needs");
        try{
            List<Need> needs = this.needDAO.getAllNeeds();
            // will return empty collection if no results
            return new ResponseEntity<List<Need>>(needs,HttpStatus.OK); 
        }
        catch(JsonProcessingException j){
            LOG.severe(j.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        catch(FileNotFoundException f){
            LOG.severe(f.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); 
        }
    }
    
    /**
     * Gets a single {@linkplain Need need} object whose name matches the passed String
     * 
     * @param searchTerm String representing the name of the desired {@link Need need} object
     * 
     * @return Response entity containing a single {@link Need need} object, or a 404 if it is not found
     */
    @GetMapping("/{searchTerm}")
    public ResponseEntity<Need> getNeed(@PathVariable String searchTerm){
        LOG.info("GET /needs/"+searchTerm);
        try{
            Need need = this.needDAO.getNeed(searchTerm);
            if(need != null){
                return new ResponseEntity<Need>(need,HttpStatus.OK);
            }else{
                // return new ResponseEntity<>(need, HttpStatus.NOT_FOUND);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);   // TODO: Make it return an empty collection
            }
        }
       catch(JsonProcessingException j){
            LOG.severe(j.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        catch(FileNotFoundException f){
            LOG.severe(f.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); 
        }
       
    }

    /**
     * Gets every {@linkplain Need need} object in the system whose name contains the passed String 
     * 
     * @param name String name that will be used to search for every 
     * {@link Need need} object whose name contains the term
     * 
     * @return Response entity containing list of all {@link Need need} objects 
     * matching the passed term, or a 404 if none found with name containg the string.
     */
    @GetMapping("/")
    public ResponseEntity<List<Need>> searchNeeds(@RequestParam String name){
        LOG.info("GET /needs/?name="+name);
        try{
            List<Need> need = this.needDAO.searchNeeds(name);
            if(need.isEmpty()){
                // return new ResponseEntity<>(need, HttpStatus.NOT_FOUND); TODO: MAKE REAL
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }else{
                return new ResponseEntity<List<Need>>(need,HttpStatus.OK);
            }
        }
       catch(JsonProcessingException j){
            LOG.severe(j.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        catch(FileNotFoundException f){
            LOG.severe(f.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); 
        }
        
        
       
    }

    /**
     * Creates a new {@linkplain Need need} in the system based on the passed need object
     * 
     * @param need {@link Need need} object to be created in the system
     * @return Response entity containing no body and a 200 code if created successfully,
     * if there is a blank field in the {@link Need need} object it will return a 400 error,
     * if there is a need in the system with the same name it will return a 419.
     */
    @PostMapping("")
    public ResponseEntity<Need> createNeed(@RequestBody Need need){
        LOG.info("POST /needs " + need);
        if (isInvalidNeed(need)) {
            LOG.warning("Invalid need: All fields must be non-null and non-empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); 
        }
        try{
            boolean works = this.needDAO.createNeed(need);
            if(works){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.valueOf(419));
            }
        }
        catch(IOException e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
       
      
    }

    /**
     * Deletes a {@linkplain Need need} in the system with a name matching the passed variable.
     * 
     * @param name String name that matches a {@link Need need} in the system to be deleted.
     * 
     * @return Response entity containing no body and a 200 code 
     * if a {@link Need need} is deleted successfully, 
     * will return 404 if there is no matching need in the system.
     */
    @DeleteMapping("/")
    public ResponseEntity<Need> deleteNeed(@RequestParam String name){
        LOG.info("DELETE /needs/?name="+name);
        try{
            boolean delete = this.needDAO.deleteNeed(name);
            if(delete){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException j){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
       
    }

    /**
     * Updates a {@linkplain Need need} in the system given the passed Need
     * containing the new state of the Need. Need will be updated based on
     * a Need with a matching name in the system.
     * 
     * @param need {@link Need need} object representing the new state of the desired need
     * 
     * @return Response entity containing no body and a 200 code if updated successfully,
     * if there is a blank field in the {@link Need need} object it will return a 400 error, 
     * if there is no {@link Need need} in the system with the same name it will return a 404. 
     */
    @PutMapping("")
    public ResponseEntity<Need> updateNeed(@RequestBody Need need){
        LOG.info("PUT /needs/"+need);
        if (isInvalidNeed(need)) {
            LOG.warning("Invalid need: All fields must be non-null and non-empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build(); 
        }
        try{
            boolean update = this.needDAO.updateNeed(need);
            if(update){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException j){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }  
    }

    /**
     * Helper method used to check if a passed {@linkplain Need need}
     * object has all required fields filled out
     * 
     * @param need {@link Need need} object to be checked for validity by method
     * 
     * @return True if the {@link Need need} has all required fields
     * and none are null or "", otherwise return false.
     */
    private boolean isInvalidNeed(Need need) {
        return need == null ||need.getName() == null || need.getName().trim().isEmpty()
                || need.getCategory() == null || need.getCategory().trim().isEmpty()
                || need.getQuantity() <= 0
                || need.getPrice() <= 0
                || (need.getStatus() != 0 && need.getStatus() != 1);
    }


}
