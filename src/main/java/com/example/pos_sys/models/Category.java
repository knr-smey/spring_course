package com.example.pos_sys.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@jakarta.persistence.Table(name = "tb_categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @Column(name = "category_name", nullable = false, length = 100)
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
