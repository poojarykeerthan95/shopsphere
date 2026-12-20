package com.shopsphere.orderservice.repository;

import com.shopsphere.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}