package com.example.demo.thepvt.repository;

import com.example.demo.thepvt.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByOrderCodeIgnoreCaseContainingOrCustomerPhoneContainingOrderByCreatedAtDesc(String orderCode, String customerPhone);
}
