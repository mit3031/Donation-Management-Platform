package com.ufund.api;
import com.ufund.Models.Need;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.ufund.DAOs.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

import com.ufund.DAOs.NeedDAO;
import com.ufund.Models.Need;

@RestController
@RequestMapping("needs")
public class NeedController {
    //Here will be the routing class for endpoints related to needs. Should take in user input, 
    //validate that all fields necessary and send it to the necessary class to execute the actual function.
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    //private NeedDAO needDAO;
    
    //creates need controller
    public NeedController(){
        //this.needDAO = needDAO;
    }
    
    @GetMapping("")
    public ResponseEntity<List<Need>> getAllNeeds() {
        LOG.info(" GET /needs");
        
            List<Need> needs = NeedDAO.getAllNeeds();
            if(needs.isEmpty()){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }else{
                return new ResponseEntity<List<Need>>(needs,HttpStatus.OK);
            }
        
    }
    
    @GetMapping("/{searchTerm}")
    public ResponseEntity<Need> getNeed(@PathVariable String searchTerm){
        LOG.info("GET /needs/"+searchTerm);
        
        Need need = NeedDAO.getNeed(searchTerm);
        if(need != null){
            return new ResponseEntity<Need>(need,HttpStatus.OK);
        }else{
          return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/")
    public ResponseEntity<List<Need>> searchNeeds(@RequestParam String name){
        LOG.info("GET /needs/?name="+name);
        List<Need> need = NeedDAO.searchNeeds(name);
        if(need.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }else{
            return new ResponseEntity<List<Need>>(need,HttpStatus.OK);
        }
       
    }

    //createNeed
    @PostMapping("")
    public ResponseEntity<Need> createNeed(@RequestBody Need need){
      LOG.info("POST /needs " + need);
      boolean novaia = NeedDAO.createNeed(need);
      if(novaia){
          return new ResponseEntity<>(HttpStatus.OK);
      }else{
          return new ResponseEntity<>(HttpStatus.valueOf(419));
      }
    }

    //deleteNeed
    @DeleteMapping("/")
    public ResponseEntity<Need> deleteNeed(@RequestParam String name){
        LOG.info("DELETE /needs/?name="+name);
        boolean delete = NeedDAO.deleteNeed(name);
        if(delete){
            return new ResponseEntity<>(HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
       
    }

    //updateNeed
    @PutMapping("")
    public ResponseEntity<Need> updateNeed(@RequestBody Need need){
        LOG.info("PUT /needs/"+need);
        boolean update = NeedDAO.updateNeed(need);
        if(update){
            return new ResponseEntity<>(HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    @ExceptionHandler(MismatchedInputException.class)
    public ResponseEntity<String> handleMismatchedInputException(MismatchedInputException ex) {
        // Log the exception for debugging purposes
        //ex.printStackTrace(); // Or use a logger

        // Provide a more specific message in the response
        return new ResponseEntity<>("Invalid input format or empty body. Please provide valid JSON data.", HttpStatus.BAD_REQUEST);
    }

  /**    @RequestMapping("/")
  public String helloWorld(){
    Need testMNeed = new Need("dsadsa", 1, 2.0, 1, "coolStuff");
    Boolean b = NeedDAO.deleteNeed(testMNeed);
    return b.toString();
  }
    */
}
