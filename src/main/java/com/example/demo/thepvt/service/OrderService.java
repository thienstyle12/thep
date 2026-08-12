package com.example.demo.thepvt.service;

import com.example.demo.thepvt.dto.CartItemDTO;
import com.example.demo.thepvt.dto.CreateOrderDTO;
import com.example.demo.thepvt.dto.OrderResponseDTO;
import com.example.demo.thepvt.entity.Order;
import com.example.demo.thepvt.entity.OrderItem;
import com.example.demo.thepvt.entity.Product;
import com.example.demo.thepvt.repository.OrderRepository;
import com.example.demo.thepvt.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponseDTO createOrder(CreateOrderDTO dto) {
        String code = "VT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Order order = Order.builder()
                .orderCode(code)
                .customerName(dto.getCustomerName())
                .customerPhone(dto.getCustomerPhone())
                .customerEmail(dto.getCustomerEmail())
                .shippingAddress(dto.getShippingAddress())
                .note(dto.getNote())
                .totalAmount(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (CartItemDTO itemDTO : dto.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại ID: " + itemDTO.getProductId()));

            BigDecimal price = product.getPricePerUnit() != null ? product.getPricePerUnit() : BigDecimal.ZERO;
            BigDecimal subtotal = price.multiply(itemDTO.getQuantity());

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .unit(product.getUnit())
                    .quantity(itemDTO.getQuantity())
                    .pricePerUnit(price)
                    .subtotal(subtotal)
                    .build();

            order.getItems().add(item);
            grandTotal = grandTotal.add(subtotal);
        }

        order.setTotalAmount(grandTotal);
        Order savedOrder = orderRepository.save(order);

        return mapToDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> trackOrders(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String q = query.trim();
        return orderRepository.findByOrderCodeIgnoreCaseContainingOrCustomerPhoneContainingOrderByCreatedAtDesc(q, q)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public OrderResponseDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng ID: " + id));
        order.setStatus(status);
        Order updated = orderRepository.save(order);
        return mapToDTO(updated);
    }

    private OrderResponseDTO mapToDTO(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .shippingAddress(order.getShippingAddress())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(i -> OrderResponseDTO.OrderItemResponseDTO.builder()
                        .productName(i.getProductName())
                        .unit(i.getUnit())
                        .quantity(i.getQuantity())
                        .pricePerUnit(i.getPricePerUnit())
                        .subtotal(i.getSubtotal())
                        .build()).toList())
                .build();
    }
}
