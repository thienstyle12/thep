package com.example.demo.thepvt.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class OrderResponseDTO {
    private Long id;
    private String orderCode;
    private String customerName;
    private String customerPhone;
    private String shippingAddress;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemResponseDTO> items;

    @Data @Builder
    public static class OrderItemResponseDTO {
        private String productName;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal pricePerUnit;
        private BigDecimal subtotal;
    }
}
