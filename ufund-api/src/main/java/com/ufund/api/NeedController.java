package com.ufund.api;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
    private NeedDAO needDAO;
    
    //creates need controller
    public NeedController(NeedDAO needDAO){
        this.needDAO = needDAO;
    }

    @GetMapping("")
    public ResponseEntity<List<Need>> getAllNeeds() {
        LOG.info(" GET /needs");
        try{
            List<Need> needs = NeedDAO.getAllNeeds();
            if(needs.isEmpty()){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }else{
                return new ResponseEntity<List<Need>>(needs,HttpStatus.OK);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{searchTerm}")
    public ResponseEntity<Need> getNeed(@PathVariable String searchTerm){
        LOG.info("GET /needs/"+searchTerm);
        try{
            Need need = NeedDAO.getNeed(searchTerm);
            if(need != null){
                return new ResponseEntity<Need>(need,HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/")
    public ResponseEntity<List<Need>> searchNeeds(@PathVariable String searchTerm){
        LOG.info("GET /needs/?name="+searchTerm);
        try{
            List<Need> need = NeedDAO.getNeed();
            if(need.isEmpty()){
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }else{
                return new ResponseEntity<List<Need>>(need,HttpStatus.OK);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //createNeed
    @PostMapping("")
    public ResponseEntity<Need> createNeed(@RequestBody Need need){
        LOG.info("POST /needs "+ need);
        try{
            boolean novaia = NeedDAO.createNeed(need);
            if(novaia){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //deleteNeed
    @DeleteMapping("")
    public ResponseEntity<Need> deleteNeed(@RequestParam String need){
        LOG.info("DELETE /needs/"+need);
        try{
            boolean delete = NeedDAO.deleteNeed(need);
            if(delete){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //updateNeed
    @PutMapping("")
    public ResponseEntity<Need> updateNeed(@RequestParam String need){
        LOG.info("PUT /needs/"+need);
        try{
            boolean update = NeedDAO.updateNeed(need);
            if(update){
                return new ResponseEntity<>(HttpStatus.OK);
            }else{
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        }
        catch(IOException e){
            LOG.log(Level.SEVERE,e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
