package com.example.pos_sys.controllers;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.example.pos_sys.dtos.orders.OrderRequestDTO;
import com.example.pos_sys.services.OrderService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders API controller + service + jpa + dtos + mapper", description = "Checkout: place and manage orders with their line items")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Map<String, Object> getAll() {
        return orderService.getAll();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOne(@PathVariable Long id) {
        return orderService.getOne(id);
    }

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody OrderRequestDTO dto) {
        return orderService.create(dto);
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @Valid @RequestBody OrderRequestDTO dto) {
        return orderService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        return orderService.delete(id);
    }

}
