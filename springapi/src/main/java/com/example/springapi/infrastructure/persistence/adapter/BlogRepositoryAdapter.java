package com.example.springapi.infrastructure.persistence.adapter;

import com.example.springapi.application.port.out.BlogRepositoryPort;
import com.example.springapi.domain.model.Blog;
import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import com.example.springapi.infrastructure.persistence.entity.BlogEntity;
import com.example.springapi.infrastructure.persistence.mapper.BlogEntityMapper;
import com.example.springapi.infrastructure.persistence.repository.BlogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BlogRepositoryAdapter implements BlogRepositoryPort {

    private final BlogJpaRepository blogJpaRepository;
    private final BlogEntityMapper blogEntityMapper;

    @Override
    public Blog save(Blog blog) {
        BlogEntity entity = blogEntityMapper.toEntity(blog);
        entity = blogJpaRepository.save(entity);
        return blogEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Blog> findById(Long id) {
        return blogJpaRepository.findById(id)
                .map(blogEntityMapper::toDomain);
    }

    @Override
    public Optional<Blog> findBySlug(String slug) {
        return blogJpaRepository.findBySlug(slug)
                .map(blogEntityMapper::toDomain);
    }

    @Override
    public Page<Blog> findAll(Pageable pageable) {
        return blogJpaRepository.findAll(pageable)
                .map(blogEntityMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        blogJpaRepository.deleteById(id);
    }

    @Override
    public List<String> findDistinctCategoriesByStatus(Status status) {
        return blogJpaRepository.findDistinctCategoryByStatus(status)
                .stream()
                .map(Category::getDisplayName)
                .toList();
    }

    @Override
    public long count() {
        return blogJpaRepository.count();
    }
}
