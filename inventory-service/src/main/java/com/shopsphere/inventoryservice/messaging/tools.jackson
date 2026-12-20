package com.shopsphere.inventoryservice.messaging;

import com.shopsphere.inventoryservice.model.InventoryItem;
import com.shopsphere.inventoryservice.repository.InventoryRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderEventListener {

    private final InventoryRepository inventoryRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper = JsonMapper.shared();

    public OrderEventListener(InventoryRepository inventoryRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.inventoryRepository = inventoryRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "order-placed", groupId = "inventory-service-group")
    @Transactional
    public void handleOrderPlaced(String message) {
        JsonNode event = jsonMapper.readTree(message);
        long orderId = event.get("orderId").asLong();
        String productId = event.get("productId").asText();
        int quantity = event.get("quantity").asInt();

        InventoryItem item = inventoryRepository.findByProductId(productId).orElse(null);
        if (item == null || item.getAvailableQuantity() < quantity) {
            String failedPayload = String.format("{\"orderId\":%d,\"productId\":\"%s\",\"reason\":\"OUT_OF_STOCK\"}", orderId, productId);
            kafkaTemplate.send("stock-failed", String.valueOf(orderId), failedPayload);
            return;
        }

        item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
        inventoryRepository.save(item);

        String reservedPayload = String.format("{\"orderId\":%d,\"productId\":\"%s\",\"quantity\":%d}", orderId, productId, quantity);
        kafkaTemplate.send("stock-reserved", String.valueOf(orderId), reservedPayload);
    }
}