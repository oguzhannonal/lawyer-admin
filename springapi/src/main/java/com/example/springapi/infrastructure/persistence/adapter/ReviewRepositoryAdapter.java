package com.example.springapi.infrastructure.persistence.adapter;

import com.example.springapi.application.port.out.ReviewRepositoryPort;
import com.example.springapi.domain.model.Review;
import com.example.springapi.domain.model.enums.ReviewStatus;
import com.example.springapi.infrastructure.persistence.entity.ReviewEntity;
import com.example.springapi.infrastructure.persistence.mapper.ReviewEntityMapper;
import com.example.springapi.infrastructure.persistence.repository.ReviewJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReviewRepositoryAdapter implements ReviewRepositoryPort {

    private final ReviewJpaRepository reviewJpaRepository;
    private final ReviewEntityMapper reviewEntityMapper;

    @Override
    public Review save(Review review) {
        ReviewEntity entity = reviewEntityMapper.toEntity(review);
        entity = reviewJpaRepository.save(entity);
        return reviewEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Review> findById(Long id) {
        return reviewJpaRepository.findById(id)
                .map(reviewEntityMapper::toDomain);
    }

    @Override
    public Page<Review> findAll(Pageable pageable) {
        return reviewJpaRepository.findAll(pageable)
                .map(reviewEntityMapper::toDomain);
    }

    @Override
    public void delete(Review review) {
        reviewJpaRepository.deleteById(review.getId());
    }

    @Override
    public List<Review> findByStatus(ReviewStatus status) {
        return reviewJpaRepository.findByStatus(status).stream()
                .map(reviewEntityMapper::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return reviewJpaRepository.count();
    }

    @Override
    public long countByStatus(ReviewStatus status) {
        return reviewJpaRepository.countByStatus(status);
    }
}
