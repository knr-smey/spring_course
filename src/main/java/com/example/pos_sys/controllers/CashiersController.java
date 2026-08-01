package com.example.pos_sys.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * CashiersController
 */
@Tag(name = "Cashiers API Crud with controller only")
@RestController
public class CashiersController {



    private final JdbcTemplate jdbcTemplate;

    public CashiersController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @GetMapping("/cashier")
    // step 1 => Function must be allow to send Object
    public Map<String, Object> getUser(){

        // get data from table
        String sql = "SELECT * FROM tb_cashiers";


        List<Map<String,Object>> cashier = jdbcTemplate.queryForList(sql);
        /*

            cashier 
            [
                {}
            ]
        
        */

        Map<String,Object> response = new HashMap<>();
        /*
            {}
        */

        response.put("status","Success" );
        response.put("data", cashier);
        /*
            {
                "status": "Success",
                "data": [
                    {id:,fullname,phone,username},
                    {id:,fullname,phone,username},
                ]
            }
        
        */
        return response;
    }

    @PostMapping("/cashier")
    public Map<String, Object> create(@RequestBody Map<String, Object> body){

        // get data from frontend
        Object f = body.get("fullname");
        Object p = body.get("phone");
        Object u = body.get("username");

        // Validation

        // debug
        // System.out.println(fullname);
        // System.out.println(phone);
        // System.out.println(username);
        
        String sql = "INSERT INTO tb_cashiers (fullname, phone, username) VALUES (?,?,?)";

        jdbcTemplate.update(sql,f,p,u);

        return Map.of("message", "Cashier inserted successfully");
    }

    @DeleteMapping("/cashier/{id}")
    public Map<String, Object> delete(@PathVariable Long id){

        String sql = "DELETE FROM tb_cashiers WHERE id = ?";

        jdbcTemplate.update(sql, id);

        return Map.of("message", "Cashier deleted successfully");
    }


    @PutMapping("/cashier/{id}")
    public Map<String, Object> update(@RequestBody Map<String, Object> body,
                                    @PathVariable Long id) {

        // Get data from frontend
        String fullname = (String) body.get("fullname");
        String phone = (String) body.get("phone");
        String username = (String) body.get("username");

        // Update record
        String sql = "UPDATE tb_cashiers SET fullname = ?, phone = ?, username = ? WHERE id = ?";

        int rows = jdbcTemplate.update(sql, fullname, phone, username, id); // return 1 or 0

        if (rows == 0) {
            return Map.of("message", "Cashier not found");
        }

        return Map.of("message", "Cashier updated successfully");
    }

}