package com.shopsphere.paymentservice.messaging;

import com.shopsphere.paymentservice.model.Payment;
import com.shopsphere.paymentservice.repository.PaymentRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class StockEventListener {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper = JsonMapper.shared();

    public StockEventListener(PaymentRepository paymentRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "stock-reserved", groupId = "payment-service-group")
    @Transactional
    public void handleStockReserved(String message) {
        JsonNode event = jsonMapper.readTree(message);
        long orderId = event.get("orderId").asLong();

        // Idempotency guard: if we already recorded this orderId, skip charging again.
        if (paymentRepository.existsByOrderId(orderId)) {
            return;
        }

        String productId = event.get("productId").asText();
        int quantity = event.get("quantity").asInt();

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setProductId(productId);
        payment.setQuantity(quantity);
        payment.setStatus("COMPLETED");
        paymentRepository.save(payment);

        String payload = String.format("{\"orderId\":%d,\"status\":\"COMPLETED\"}", orderId);
        kafkaTemplate.send("payment-completed", String.valueOf(orderId), payload);
    }
}