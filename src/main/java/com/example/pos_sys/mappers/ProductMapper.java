package com.example.pos_sys.mappers;

import org.springframework.stereotype.Component;

import com.example.pos_sys.dtos.products.ProductRequestDTO;
import com.example.pos_sys.dtos.products.ProductResponseDTO;
import com.example.pos_sys.models.Category;
import com.example.pos_sys.models.Product;
import com.example.pos_sys.repositories.CategoryRepository;

import jakarta.persistence.EntityNotFoundException;

@Component
public class ProductMapper {

    private final CategoryRepository categoryRepository;

    public ProductMapper(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Product toEntity(ProductRequestDTO dto) {
        Product product = new Product();
        product.setProduct_name(dto.getProduct_name());
        product.setPrice(dto.getPrice());
        product.setImage(dto.getImage());
        product.setCategory(resolveCategory(dto.getCategory_id()));
        //product: {product_name, price, image, category_id}
        return product;
    }

    //                       old data if found  new data update
    public void updateEntity(Product product, ProductRequestDTO dto) {
        product.setProduct_name(dto.getProduct_name());
        product.setPrice(dto.getPrice());
        product.setImage(dto.getImage());
        product.setCategory(resolveCategory(dto.getCategory_id()));
    }

    public ProductResponseDTO toResponseDTO(Product product) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(product.getId());
        dto.setProduct_name(product.getProduct_name());
        dto.setPrice(product.getPrice());
        dto.setImage(product.getImage());

        Category category = product.getCategory();
        if (category != null) {
            dto.setCategory_id(category.getId());
            dto.setCategory_name(category.getCategory_name());
        }

        return dto;
    }

    private Category resolveCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException("Category not found with id: " + categoryId));
    }

}
