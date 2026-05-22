package com.example.springapi.application.port.out;

import com.example.springapi.domain.model.Review;
import com.example.springapi.domain.model.enums.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ReviewRepositoryPort {
    Review save(Review review);
    Optional<Review> findById(Long id);
    Page<Review> findAll(Pageable pageable);
    void delete(Review review);
    List<Review> findByStatus(ReviewStatus status);
    long count();
    long countByStatus(ReviewStatus status);
}
