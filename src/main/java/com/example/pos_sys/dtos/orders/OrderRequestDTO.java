package com.example.pos_sys.dtos.orders;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

// សំណើកម្មង់ (checkout)៖ តុ + អ្នកគិតលុយ + វិធីទូទាត់ + បញ្ជីទំនិញ
// unit_price/total/subtotal មិនមែនមកពី client ទេ ព្រោះ server ជាអ្នកគណនាដោយផ្អែកលើតម្លៃផលិតផលបច្ចុប្បន្ន
@Data
public class OrderRequestDTO {

    private Long table_id;

    private Long cashier_id;

    private Integer queue_no;

    private String payment_method;

    @NotEmpty(message = "Order musOrderRequestDTO {t contain at least one item")
    @Valid
    private List<OrderItemRequestDTO> items;

}
