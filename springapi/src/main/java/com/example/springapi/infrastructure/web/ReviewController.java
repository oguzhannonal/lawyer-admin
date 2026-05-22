package com.example.springapi.infrastructure.web;

import com.example.springapi.application.dto.review.ReviewResponse;
import com.example.springapi.application.dto.review.ReviewStatsResponse;
import com.example.springapi.application.dto.review.SubmitReviewRequest;
import com.example.springapi.application.service.ReviewService;
import com.example.springapi.domain.model.enums.ReviewStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<ReviewResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(reviewService.getAllReviews(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReviewResponse> deleteById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.deleteReview(id));
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> submit(@Valid @RequestBody SubmitReviewRequest request) {
        return ResponseEntity.ok(reviewService.submitReview(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReviewResponse> updateStatus(@PathVariable Long id,
                                                       @RequestParam ReviewStatus status) {
        return ResponseEntity.ok(reviewService.updateReviewStatus(id, status));
    }

    @GetMapping("/stats")
    public ResponseEntity<ReviewStatsResponse> getStats() {
        return ResponseEntity.ok(reviewService.getReviewStats());
    }
}
