package com.ufund.api;
import com.ufund.Models.Need;
import com.ufund.DAOs.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class NeedController {
    //Here will be the routing class for endpoints related to needs. Should take in user input, validate that all fields necessary and send it to the necessary class to execute the actual function.

    @RequestMapping("/")
  public String helloWorld(){
    return "hello world!";
  }
}
