package com.example.demo.thepvt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private String sku;
    private String category;
    private Long categoryId;
    private String specifications;
    private String unit;
    private BigDecimal pricePerUnit;
    private BigDecimal stockQuantity;
    private String description;
    private String badge;
    private String imageUrl;
}
