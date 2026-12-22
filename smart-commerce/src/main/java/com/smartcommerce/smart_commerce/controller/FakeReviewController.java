
package com.smartcommerce.smart_commerce.controller;

import com.smartcommerce.smart_commerce.service.FakeReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class FakeReviewController {

    private final FakeReviewService fakeReviewService;

    public FakeReviewController(FakeReviewService fakeReviewService) {
        this.fakeReviewService = fakeReviewService;
    }

    @PostMapping("/check")
    public ResponseEntity<?> checkReview(
            @RequestBody Map<String, String> request) {

        String review = request.get("review");

        if (review == null || review.trim().length() < 10) {
            return ResponseEntity.badRequest().body(
                    Map.of("error",
                    "Please enter a review with at least 10 characters.")
            );
        }

        try {
            Map<String, Object> result =
                    fakeReviewService.checkReview(review);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.status(503).body(
                    Map.of("error",
                    "Review detection service is unavailable. Check that Python API is running.")
            );
        }
    }
}

