package com.example.pos_sys.dtos.products;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductRequestDTO {

    @NotBlank(message = "Product Name is required")
    @Size(max = 100, message = "Product name must be under 100 character")
    private String product_name;

    @NotNull(message = "category is required")
    private Long category_id;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false)
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;

    @Size(max = 255, message = "Image must be under 255 character")
    private String image;

}
