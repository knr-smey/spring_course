package com.example.pos_sys.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class Category {
    private Long id;



    @NotBlank
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category_name;


    /*  
        if no lombok library use property get and set

        public void setCategory(String category){
            this.category_name = category;
        }

        public String getCategory(){
            return this.category_name;
        }

    */


}
