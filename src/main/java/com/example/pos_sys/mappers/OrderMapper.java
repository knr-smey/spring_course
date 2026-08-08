package com.example.pos_sys.mappers;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.example.pos_sys.dtos.orders.OrderDetailResponseDTO;
import com.example.pos_sys.dtos.orders.OrderItemRequestDTO;
import com.example.pos_sys.dtos.orders.OrderRequestDTO;
import com.example.pos_sys.dtos.orders.OrderResponseDTO;
import com.example.pos_sys.models.Order;
import com.example.pos_sys.models.OrderDetail;
import com.example.pos_sys.models.Product;
import com.example.pos_sys.models.Table;
import com.example.pos_sys.repositories.ProductRepository;
import com.example.pos_sys.repositories.TableRepository;

import jakarta.persistence.EntityNotFoundException;

@Component
public class OrderMapper {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final TableRepository tableRepository;
    private final ProductRepository productRepository;
    private final JdbcTemplate jdbcTemplate;

    public OrderMapper(TableRepository tableRepository, ProductRepository productRepository, JdbcTemplate jdbcTemplate) {
        this.tableRepository = tableRepository;
        this.productRepository = productRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // បង្កើត Order ថ្មីពីសំណើ checkout៖ ថ្លៃនីមួយៗ និងសរុប ត្រូវបានគណនានៅទីនេះ មិនមកពី client ទេ
    public Order toEntity(OrderRequestDTO dto) {
        Order order = new Order();
        order.setTable(resolveTable(dto.getTable_id()));
        order.setCashierId(dto.getCashier_id());
        order.setQueueNo(dto.getQueue_no());
        order.setPaymentMethod(dto.getPayment_method());
        order.setTimeIn(LocalDateTime.now());

        applyItems(order, dto.getItems());
        return order;
    }

    // កែប្រែ order ដែលមានស្រាប់៖ ជំនួសមុខម្ហូបចាស់ទាំងអស់ដោយបញ្ជីថ្មី ហើយគណនាសរុបឡើងវិញ
    public void updateEntity(Order order, OrderRequestDTO dto) {
        order.setTable(resolveTable(dto.getTable_id()));
        order.setCashierId(dto.getCashier_id());
        order.setQueueNo(dto.getQueue_no());
        order.setPaymentMethod(dto.getPayment_method());

        order.getItems().clear();
        applyItems(order, dto.getItems());
    }

    private void applyItems(Order order, List<OrderItemRequestDTO> itemDtos) {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemRequestDTO itemDto : itemDtos) {
            // find product id
            Product product = productRepository.findById(itemDto.getProduct_id())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + itemDto.getProduct_id()));
        
            BigDecimal discountPercent = itemDto.getDiscount_percent() != null ? itemDto.getDiscount_percent() : BigDecimal.ZERO;
            BigDecimal unitPrice = product.getPrice();

            /*
                e.g:
                
                1.50 × 1 = 1.50
                1 − (10/100) = 0.90
                1.50 × 0.90 = 1.35
            
            */
            BigDecimal lineTotal = unitPrice
                    .multiply(BigDecimal.valueOf(itemDto.getQty()))
                    .multiply(BigDecimal.ONE.subtract(discountPercent.divide(HUNDRED)))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQty(itemDto.getQty());
            detail.setUnitPrice(unitPrice);
            detail.setDiscountPercent(discountPercent);
            detail.setTotal(lineTotal);

            order.getItems().add(detail);
            subtotal = subtotal.add(lineTotal);
        }

        order.setSubtotal(subtotal);
    }

    public OrderResponseDTO toResponseDTO(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setQueue_no(order.getQueueNo());
        dto.setTime_in(order.getTimeIn());
        dto.setTime_out(order.getTimeOut());
        dto.setPayment_method(order.getPaymentMethod());
        dto.setSubtotal(order.getSubtotal());

        Table table = order.getTable();
        if (table != null) {
            dto.setTable_id(table.getId());
            dto.setTable_name(table.getTableName());
        }

        Long cashierId = order.getCashierId();
        dto.setCashier_id(cashierId);
        dto.setCashier_name(resolveCashierName(cashierId));

        dto.setItems(order.getItems().stream()
                .map(this::toItemResponseDTO)
                .collect(Collectors.toList()));

        return dto;
    }

    private OrderDetailResponseDTO toItemResponseDTO(OrderDetail detail) {
        OrderDetailResponseDTO dto = new OrderDetailResponseDTO();
        dto.setId(detail.getId());
        dto.setQty(detail.getQty());
        dto.setUnit_price(detail.getUnitPrice());
        dto.setDiscount_percent(detail.getDiscountPercent());
        dto.setTotal(detail.getTotal());

        Product product = detail.getProduct();
        dto.setProduct_id(product.getId());
        dto.setProduct_name(product.getProduct_name());

        return dto;
    }

    private Table resolveTable(Long tableId) {
        if (tableId == null) {
            return null;
        }
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new EntityNotFoundException("Table not found with id: " + tableId));
    }

    // Cashier គ្មាន entity/JPA ទេ (គ្រប់គ្រងដោយ CashiersController តាម JdbcTemplate)
    // ដូច្នេះទាញយកឈ្មោះសម្រាប់តែបង្ហាញលទ្ធផលប៉ុណ្ណោះ មិនប៉ះពាល់ដល់ការរក្សាទុកទេ
    private String resolveCashierName(Long cashierId) {
        if (cashierId == null) {
            return null;
        }
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT fullname FROM tb_cashiers WHERE id = ?",
                    String.class, cashierId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

}
