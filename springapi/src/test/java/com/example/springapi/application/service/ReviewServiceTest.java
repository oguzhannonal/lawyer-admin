package com.example.springapi.application.service;

import com.example.springapi.application.dto.review.ReviewResponse;
import com.example.springapi.application.dto.review.ReviewStatsResponse;
import com.example.springapi.application.dto.review.SubmitReviewRequest;
import com.example.springapi.application.port.out.ReviewRepositoryPort;
import com.example.springapi.domain.model.Review;
import com.example.springapi.domain.model.enums.ReviewStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepositoryPort reviewRepositoryPort;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewRepositoryPort);
    }

    @Test
    void getReviewById_shouldReturnReview_whenExists() {
        Review review = Review.builder()
                .id(1L)
                .name("Ahmet")
                .comment("Harika")
                .rating(5)
                .status(ReviewStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();

        when(reviewRepositoryPort.findById(1L)).thenReturn(Optional.of(review));

        ReviewResponse response = reviewService.getReviewById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Ahmet");
        assertThat(response.getRating()).isEqualTo(5);
        assertThat(response.getStatus()).isEqualTo(ReviewStatus.APPROVED);
    }

    @Test
    void getReviewById_shouldThrow_whenNotFound() {
        when(reviewRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.getReviewById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Review not found");
    }

    @Test
    void submitReview_shouldSaveWithPendingStatus() {
        SubmitReviewRequest request = SubmitReviewRequest.builder()
                .name("Test User")
                .comment("Nice service")
                .rating(4)
                .build();

        Review saved = Review.builder()
                .id(1L)
                .name("Test User")
                .comment("Nice service")
                .rating(4)
                .status(ReviewStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(reviewRepositoryPort.save(any(Review.class))).thenReturn(saved);

        ReviewResponse response = reviewService.submitReview(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Test User");
        assertThat(response.getRating()).isEqualTo(4);
        verify(reviewRepositoryPort).save(argThat(r ->
                r.getStatus() == ReviewStatus.PENDING
        ));
    }

    @Test
    void updateReviewStatus_shouldChangeStatus() {
        Review review = Review.builder()
                .id(1L)
                .name("Test")
                .status(ReviewStatus.PENDING)
                .build();

        Review approved = Review.builder()
                .id(1L)
                .name("Test")
                .status(ReviewStatus.APPROVED)
                .build();

        when(reviewRepositoryPort.findById(1L)).thenReturn(Optional.of(review));
        when(reviewRepositoryPort.save(any(Review.class))).thenReturn(approved);

        ReviewResponse response = reviewService.updateReviewStatus(1L, ReviewStatus.APPROVED);

        assertThat(response.getStatus()).isEqualTo(ReviewStatus.APPROVED);
        verify(reviewRepositoryPort).save(argThat(r -> r.getStatus() == ReviewStatus.APPROVED));
    }

    @Test
    void updateReviewStatus_shouldThrow_whenNotFound() {
        when(reviewRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.updateReviewStatus(999L, ReviewStatus.APPROVED))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Review not found");
    }

    @Test
    void deleteReview_shouldDelete_whenExists() {
        Review review = Review.builder().id(1L).name("Test").build();
        when(reviewRepositoryPort.findById(1L)).thenReturn(Optional.of(review));

        ReviewResponse response = reviewService.deleteReview(1L);

        assertThat(response.getId()).isEqualTo(1L);
        verify(reviewRepositoryPort).delete(review);
    }

    @Test
    void deleteReview_shouldThrow_whenNotFound() {
        when(reviewRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.deleteReview(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Review not found");
    }

    @Test
    void getAllReviews_shouldReturnPagedResults() {
        Review r1 = Review.builder().id(1L).name("A").rating(5).status(ReviewStatus.APPROVED).build();
        Review r2 = Review.builder().id(2L).name("B").rating(3).status(ReviewStatus.PENDING).build();

        Page<Review> page = new PageImpl<>(List.of(r1, r2));
        when(reviewRepositoryPort.findAll(any(PageRequest.class))).thenReturn(page);

        Page<ReviewResponse> result = reviewService.getAllReviews(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getName()).isEqualTo("A");
    }

    @Test
    void getReviewStats_shouldReturnCorrectCounts() {
        when(reviewRepositoryPort.count()).thenReturn(10L);
        when(reviewRepositoryPort.countByStatus(ReviewStatus.PENDING)).thenReturn(3L);
        when(reviewRepositoryPort.countByStatus(ReviewStatus.APPROVED)).thenReturn(5L);
        when(reviewRepositoryPort.countByStatus(ReviewStatus.REJECTED)).thenReturn(2L);

        ReviewStatsResponse stats = reviewService.getReviewStats();

        assertThat(stats.getTotal()).isEqualTo(10);
        assertThat(stats.getPending()).isEqualTo(3);
        assertThat(stats.getApproved()).isEqualTo(5);
        assertThat(stats.getRejected()).isEqualTo(2);
    }
}
