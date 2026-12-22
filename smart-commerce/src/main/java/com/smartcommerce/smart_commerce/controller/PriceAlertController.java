
package com.smartcommerce.smart_commerce.controller;

import com.smartcommerce.smart_commerce.entity.PriceHistory;
import com.smartcommerce.smart_commerce.service.PriceAlertService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/price-alerts")
public class PriceAlertController {

    private final PriceAlertService priceAlertService;

    public PriceAlertController(PriceAlertService priceAlertService) {
        this.priceAlertService = priceAlertService;
    }

    @PostMapping("/record")
    public ResponseEntity<?> recordPrice(
            @RequestBody Map<String, Object> request) {
        try {
            Long productId = Long.valueOf(
                    request.get("productId").toString());

            double price = Double.parseDouble(
                    request.get("price").toString());

            PriceHistory history =
                    priceAlertService.recordPrice(productId, price);

            return ResponseEntity.ok(Map.of(
                    "message", "Price recorded successfully.",
                    "productId", history.getProductId(),
                    "price", history.getPrice()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid product ID or price."));
        }
    }

    @GetMapping("/{productId}/history")
    public ResponseEntity<List<PriceHistory>> getHistory(
            @PathVariable Long productId) {
        return ResponseEntity.ok(
                priceAlertService.getPriceHistory(productId));
    }

    @GetMapping("/{productId}/check")
    public ResponseEntity<?> checkPrice(
            @PathVariable Long productId,
            @RequestParam double targetPrice) {
        try {
            boolean belowTarget = priceAlertService
                    .isPriceBelowTarget(productId, targetPrice);

            return ResponseEntity.ok(Map.of(
                    "productId", productId,
                    "targetPrice", targetPrice,
                    "priceBelowTarget", belowTarget
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
}
}

