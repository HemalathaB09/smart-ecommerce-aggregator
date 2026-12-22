
package com.smartcommerce.smart_commerce.service;

import com.smartcommerce.smart_commerce.entity.PriceHistory;
import com.smartcommerce.smart_commerce.repository.PriceHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PriceAlertService {

    private final PriceHistoryRepository priceHistoryRepository;

    public PriceAlertService(
            PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Transactional
    public PriceHistory recordPrice(Long productId, double price) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Invalid product price.");
        }

        PriceHistory history = new PriceHistory(productId, price);
        return priceHistoryRepository.save(history);
    }

    public List<PriceHistory> getPriceHistory(Long productId) {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }

        return priceHistoryRepository
                .findByProductIdOrderByRecordedAtDesc(productId);
    }

    public boolean isPriceBelowTarget(Long productId, double targetPrice) {
        if (!Double.isFinite(targetPrice) || targetPrice < 0) {
            throw new IllegalArgumentException("Invalid target price.");
        }

        List<PriceHistory> history = getPriceHistory(productId);

        return !history.isEmpty()
                && history.get(0).getPrice() < targetPrice;
    }
}
