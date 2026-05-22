package com.example.springapi.infrastructure.persistence.repository;

import com.example.springapi.domain.model.enums.ReviewStatus;
import com.example.springapi.infrastructure.persistence.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewJpaRepository extends JpaRepository<ReviewEntity, Long> {
    List<ReviewEntity> findByStatus(ReviewStatus status);
    long countByStatus(ReviewStatus status);
}
