package com.shopsphere.orderservice.controller;

import com.shopsphere.orderservice.model.Order;
import com.shopsphere.orderservice.model.OrderStatus;
import com.shopsphere.orderservice.repository.OrderRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderController(OrderRepository orderRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record CreateOrderRequest(
            @NotBlank String customerId,
            @NotBlank String productId,
            @Min(1) int quantity
    ) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setProductId(request.productId());
        order.setQuantity(request.quantity());
        order.setStatus(OrderStatus.PENDING);

        Order saved = orderRepository.save(order);

        String payload = String.format(
                "{\"orderId\":%d,\"productId\":\"%s\",\"quantity\":%d}",
                saved.getId(), saved.getProductId(), saved.getQuantity()
        );
        kafkaTemplate.send("order-placed", String.valueOf(saved.getId()), payload);

        return saved;
    }

    @GetMapping
    public List<Order> listOrders() {
        return orderRepository.findAll();
    }
}