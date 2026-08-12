package com.example.demo.thepvt.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDTO {
    @NotNull(message = "ID sản phẩm không được trống")
    private Long productId;

    @NotNull(message = "Số lượng không được trống")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    private BigDecimal quantity;
}
