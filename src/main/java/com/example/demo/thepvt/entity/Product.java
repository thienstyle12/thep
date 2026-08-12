package com.example.demo.thepvt.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    private String name;
    private String sku;
    private String specifications;
    private String unit;
    private BigDecimal pricePerUnit;
    private BigDecimal stockQuantity;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String badge;
    private String imageUrl;
    private Boolean isActive;
    private LocalDateTime createdAt;
}