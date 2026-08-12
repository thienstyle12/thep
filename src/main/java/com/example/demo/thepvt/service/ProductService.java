package com.example.demo.thepvt.service;

import com.example.demo.thepvt.dto.ProductDTO;
import com.example.demo.thepvt.entity.Category;
import com.example.demo.thepvt.entity.Product;
import com.example.demo.thepvt.repository.CategoryRepository;
import com.example.demo.thepvt.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<ProductDTO> getActiveProducts(Long categoryId) {
        List<Product> products = (categoryId != null)
                ? productRepository.findByCategoryIdAndIsActiveTrue(categoryId)
                : productRepository.findByIsActiveTrue();

        return products.stream().map(this::mapToDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProductsForAdmin() {
        return productRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + id));
        return mapToDTO(p);
    }

    @Transactional
    public ProductDTO createProduct(ProductDTO dto) {
        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }

        Product p = Product.builder()
                .name(dto.getName())
                .sku(dto.getSku() != null ? dto.getSku() : "VT-" + System.currentTimeMillis() % 100000)
                .category(category)
                .specifications(dto.getSpecifications())
                .unit(dto.getUnit() != null ? dto.getUnit() : "Kg")
                .pricePerUnit(dto.getPricePerUnit() != null ? dto.getPricePerUnit() : java.math.BigDecimal.ZERO)
                .stockQuantity(dto.getStockQuantity() != null ? dto.getStockQuantity() : java.math.BigDecimal.valueOf(500))
                .description(dto.getDescription())
                .badge(dto.getBadge() != null ? dto.getBadge() : "Sẵn Kho")
                .imageUrl(dto.getImageUrl() != null && !dto.getImageUrl().isBlank()
                        ? dto.getImageUrl()
                        : "https://images.unsplash.com/photo-1504917595217-d4dc5ebe6122?w=600")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        Product saved = productRepository.save(p);
        return mapToDTO(saved);
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + id));

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
            p.setCategory(category);
        }

        if (dto.getName() != null) p.setName(dto.getName());
        if (dto.getSku() != null) p.setSku(dto.getSku());
        if (dto.getSpecifications() != null) p.setSpecifications(dto.getSpecifications());
        if (dto.getUnit() != null) p.setUnit(dto.getUnit());
        if (dto.getPricePerUnit() != null) p.setPricePerUnit(dto.getPricePerUnit());
        if (dto.getStockQuantity() != null) p.setStockQuantity(dto.getStockQuantity());
        if (dto.getDescription() != null) p.setDescription(dto.getDescription());
        if (dto.getBadge() != null) p.setBadge(dto.getBadge());
        if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) p.setImageUrl(dto.getImageUrl());

        Product updated = productRepository.save(p);
        return mapToDTO(updated);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + id));
        productRepository.delete(p);
    }

    private ProductDTO mapToDTO(Product p) {
        return ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .sku(p.getSku())
                .category(p.getCategory() != null ? p.getCategory().getName() : "")
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .specifications(p.getSpecifications())
                .unit(p.getUnit())
                .pricePerUnit(p.getPricePerUnit())
                .stockQuantity(p.getStockQuantity())
                .description(p.getDescription())
                .badge(p.getBadge())
                .imageUrl(p.getImageUrl())
                .build();
    }
}
