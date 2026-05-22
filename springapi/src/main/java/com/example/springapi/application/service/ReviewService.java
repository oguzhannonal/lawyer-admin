package com.example.springapi.application.service;

import com.example.springapi.application.dto.review.ReviewResponse;
import com.example.springapi.application.dto.review.ReviewStatsResponse;
import com.example.springapi.application.dto.review.SubmitReviewRequest;
import com.example.springapi.application.port.out.ReviewRepositoryPort;
import com.example.springapi.domain.model.Review;
import com.example.springapi.domain.model.enums.ReviewStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepositoryPort reviewRepositoryPort;

    public Page<ReviewResponse> getAllReviews(Pageable pageable) {
        return reviewRepositoryPort.findAll(pageable)
                .map(this::toResponse);
    }

    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
        return toResponse(review);
    }

    @Transactional
    public ReviewResponse submitReview(SubmitReviewRequest request) {
        Review review = Review.builder()
                .name(request.getName())
                .comment(request.getComment())
                .rating(request.getRating())
                .status(request.getStatus())
                .ipAddress(request.getIpAddress())
                .build();
        return toResponse(reviewRepositoryPort.save(review));
    }

    @Transactional
    public ReviewResponse updateReviewStatus(Long id, ReviewStatus status) {
        Review review = reviewRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
        if (status == ReviewStatus.APPROVED) {
            review.approve();
        } else if (status == ReviewStatus.REJECTED) {
            review.reject();
        } else {
            review.setStatus(status);
        }
        return toResponse(reviewRepositoryPort.save(review));
    }

    @Transactional
    public ReviewResponse deleteReview(Long id) {
        Review review = reviewRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
        reviewRepositoryPort.delete(review);
        return toResponse(review);
    }

    public ReviewStatsResponse getReviewStats() {
        long total = reviewRepositoryPort.count();
        long pending = reviewRepositoryPort.countByStatus(ReviewStatus.PENDING);
        long approved = reviewRepositoryPort.countByStatus(ReviewStatus.APPROVED);
        long rejected = reviewRepositoryPort.countByStatus(ReviewStatus.REJECTED);

        return ReviewStatsResponse.builder()
                .total(total)
                .pending(pending)
                .approved(approved)
                .rejected(rejected)
                .build();
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .name(review.getName())
                .comment(review.getComment())
                .rating(review.getRating())
                .status(review.getStatus())
                .ipAddress(review.getIpAddress())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
