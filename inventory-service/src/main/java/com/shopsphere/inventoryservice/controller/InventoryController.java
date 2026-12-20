package com.shopsphere.inventoryservice.controller;

import com.shopsphere.inventoryservice.model.InventoryItem;
import com.shopsphere.inventoryservice.repository.InventoryRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public record UpsertStockRequest(@NotBlank String productId, @Min(0) int availableQuantity) {}

    @PostMapping
    public InventoryItem upsertStock(@Valid @RequestBody UpsertStockRequest request) {
        InventoryItem item = inventoryRepository.findByProductId(request.productId())
                .orElseGet(InventoryItem::new);
        item.setProductId(request.productId());
        item.setAvailableQuantity(request.availableQuantity());
        return inventoryRepository.save(item);
    }

    @GetMapping
    public List<InventoryItem> listStock() {
        return inventoryRepository.findAll();
    }
}