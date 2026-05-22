package com.example.springapi.infrastructure.persistence.repository;

import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import com.example.springapi.infrastructure.persistence.entity.BlogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BlogJpaRepository extends JpaRepository<BlogEntity, Long> {
    Page<BlogEntity> findByStatus(Status status, Pageable pageable);
    Optional<BlogEntity> findBySlug(String slug);

    @Query("SELECT DISTINCT b.category FROM BlogEntity b WHERE b.status = :status")
    List<Category> findDistinctCategoryByStatus(@Param("status") Status status);
}
