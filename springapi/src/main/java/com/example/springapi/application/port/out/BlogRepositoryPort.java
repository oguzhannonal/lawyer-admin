package com.example.springapi.application.port.out;

import com.example.springapi.domain.model.Blog;
import com.example.springapi.domain.model.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BlogRepositoryPort {
    Blog save(Blog blog);
    Optional<Blog> findById(Long id);
    Optional<Blog> findBySlug(String slug);
    Page<Blog> findAll(Pageable pageable);
    void deleteById(Long id);
    List<String> findDistinctCategoriesByStatus(Status status);
    long count();
}
