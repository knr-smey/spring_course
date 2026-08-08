package com.example.pos_sys.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.pos_sys.dtos.orders.OrderRequestDTO;
import com.example.pos_sys.dtos.orders.OrderResponseDTO;
import com.example.pos_sys.mappers.OrderMapper;
import com.example.pos_sys.models.Order;
import com.example.pos_sys.repositories.OrderRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
    }

    public Map<String, Object> getAll() {
        List<OrderResponseDTO> data = orderRepository.findAll().stream()
                .map(orderMapper::toResponseDTO)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("data", data);
        return response;
    }

    public Map<String, Object> getOne(Long id) {
        Optional<Order> found = orderRepository.findById(id);
        if (found.isEmpty()) {
            return Map.of("status", "Error", "message", "Order not found");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("data", orderMapper.toResponseDTO(found.get()));
        return response;
    }

    // checkout៖ ភ្ញៀវផ្ញើ table_id/cashier_id/payment_method + បញ្ជីទំនិញ, server គណនាតម្លៃ និងរក្សាទុក Order + OrderDetails
    public Map<String, Object> create(OrderRequestDTO dto) {
        try {
            Order saved = orderRepository.save(orderMapper.toEntity(dto));
            return Map.of("message", "Order created successfully",
                          "data", orderMapper.toResponseDTO(saved));
        } catch (EntityNotFoundException e) {
            return Map.of("status", "Error", "message", e.getMessage());
        }
    }

    public Map<String, Object> update(Long id, OrderRequestDTO dto) {
        Optional<Order> found = orderRepository.findById(id);
        if (found.isEmpty()) {
            return Map.of("status", "Error", "message", "Order not found");
        }

        try {
            Order order = found.get();
            orderMapper.updateEntity(order, dto);
            Order saved = orderRepository.save(order);
            return Map.of("message", "Order updated successfully",
                          "data", orderMapper.toResponseDTO(saved));
        } catch (EntityNotFoundException e) {
            return Map.of("status", "Error", "message", e.getMessage());
        }
    }

    public Map<String, Object> delete(Long id) {
        if (!orderRepository.existsById(id)) {
            return Map.of("status", "Error", "message", "Order not found");
        }
        orderRepository.deleteById(id);
        return Map.of("message", "Order deleted successfully");
    }
}
