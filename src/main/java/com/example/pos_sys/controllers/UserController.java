package com.example.pos_sys.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

/*
    METHOD   =>  post,get,put,delete        
    REST     =>  /create-user, /get-user, /update-user, /delete-user : Deference endpoint
    RESTFULL =>  /user?method=(post||get||put||delete)

*/
@Tag(name = "User API create only Endpoint")
@RestController // @GetMapping @PostMapping @PutMapping @DeleteMapping...
public class UserController {
    
    @GetMapping("/user")
    // step 1 => Function must be allow to send Object
    public Map<String, Object> getUser(){

        // step 2 create one object 
        Map<String, Object> user = new HashMap<>();

        // step 3 add key and value to that obj
        user.put("id", 1);
        user.put("name", "John");

        // step 4 send obj to frontend
        return user;
    }

    @PostMapping("/user")
    public String createUser(String name){
       // Validation
       // Insert data database
       // Response status 201 ("created")

        return "User Created";
    }

    @PutMapping("/user")
    public String updateUser(String name){
       // Validation
       // Insert data database
       // Response status 201 ("created")

        return "Update Success";
    }

    @DeleteMapping("/user")
    public String Delete(String name){
       // Validation
       // Insert data database
       // Response status 201 ("created")

        return "Delete Success";
    }

}
