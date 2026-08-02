package com.example.pos_sys.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.*;

import com.example.pos_sys.dtos.products.ProductRequestDTO;
import com.example.pos_sys.dtos.products.ProductResponseDTO;
import com.example.pos_sys.mappers.ProductMapper;
import com.example.pos_sys.models.Product;
import com.example.pos_sys.repositories.ProductRepository;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products API controller + model + jpa + dtos + mapper", description = "Manage products")
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductController(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @GetMapping
    public Map<String, Object> getAll() {
        List<ProductResponseDTO> data = productRepository.findAll().stream()
                .map(productMapper::toResponseDTO)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("data", data);
        return response;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOne(@PathVariable Long id) {
        Optional<Product> found = productRepository.findById(id);
        if (found.isEmpty()) {
            return Map.of("status", "Error", "message", "Product not found");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "Success");
        response.put("data", productMapper.toResponseDTO(found.get()));
        return response;
    }

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody ProductRequestDTO dto) {
        try {
            Product saved = productRepository.save(productMapper.toEntity(dto));
            return Map.of("message", "Product created successfully",
                          "data", productMapper.toResponseDTO(saved));
        } catch (EntityNotFoundException e) {
            return Map.of("status", "Error", "message", e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO dto) {
        Optional<Product> found = productRepository.findById(id);
        if (found.isEmpty()) {
            return Map.of("status", "Error", "message", "Product not found");
        }

        try {
            Product product = found.get();
            productMapper.updateEntity(product, dto);
            Product saved = productRepository.save(product);
            return Map.of("message", "Product updated successfully",
                          "data", productMapper.toResponseDTO(saved));
        } catch (EntityNotFoundException e) {
            return Map.of("status", "Error", "message", e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return Map.of("status", "Error", "message", "Product not found");
        }
        productRepository.deleteById(id);
        return Map.of("message", "Product deleted successfully");
    }
}
