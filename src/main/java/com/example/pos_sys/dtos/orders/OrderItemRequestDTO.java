package com.example.pos_sys.dtos.orders;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// មួយបន្ទាត់ក្នុងកន្ត្រកទំនិញ៖ ភ្ញៀវជ្រើសផលិតផលមួយ និងចំនួន, mapper ជាអ្នកគណនាថ្លៃ
@Data
public class OrderItemRequestDTO {

    @NotNull(message = "product_id is required")
    private Long product_id;

    @NotNull(message = "qty is required")
    @Min(value = 1, message = "qty must be at least 1")
    private Integer qty;

    @DecimalMin(value = "0.0", message = "discount_percent cannot be negative")
    @DecimalMax(value = "100.0", message = "discount_percent cannot exceed 100")
    private BigDecimal discount_percent = BigDecimal.ZERO;

}
