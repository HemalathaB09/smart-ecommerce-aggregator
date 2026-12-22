
package com.smartcommerce.smart_commerce.repository;

import com.smartcommerce.smart_commerce.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PriceHistoryRepository
        extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByProductIdOrderByRecordedAtDesc(
            Long productId);
}

