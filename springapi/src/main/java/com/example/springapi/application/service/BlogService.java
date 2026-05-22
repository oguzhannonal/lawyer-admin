package com.example.springapi.application.service;

import com.example.springapi.application.dto.blog.BlogResponse;
import com.example.springapi.application.dto.blog.CreateAndUpdateBlogRequest;
import com.example.springapi.application.port.out.BlogRepositoryPort;
import com.example.springapi.domain.model.Blog;
import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepositoryPort blogRepositoryPort;

    public Page<BlogResponse> getAllBlogs(Pageable pageable) {
        return blogRepositoryPort.findAll(pageable)
                .map(this::toResponse);
    }

    public BlogResponse getBlogById(Long id) {
        Blog blog = blogRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));
        return toResponse(blog);
    }

    public BlogResponse getBlogBySlug(String slug) {
        Blog blog = blogRepositoryPort.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Blog not found with slug: " + slug));
        return toResponse(blog);
    }

    @Transactional
    public BlogResponse createBlog(CreateAndUpdateBlogRequest request) {
        Blog blog = Blog.builder()
                .title(request.getTitle())
                .slug(generateSlug(request.getTitle()))
                .excerpt(request.getExcerpt())
                .content(request.getContent())
                .category(request.getCategory())
                .status(request.getStatus())
                .metaTitle(request.getMetaTitle())
                .metaDescription(request.getMetaDescription())
                .build();
        return toResponse(blogRepositoryPort.save(blog));
    }

    @Transactional
    public BlogResponse updateBlog(Long id, CreateAndUpdateBlogRequest request) {
        Blog blog = blogRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));

        blog.setTitle(request.getTitle());
        blog.setSlug(generateSlug(request.getTitle()));
        blog.setExcerpt(request.getExcerpt());
        blog.setContent(request.getContent());
        blog.setCategory(request.getCategory());
        blog.setStatus(request.getStatus());
        blog.setMetaTitle(request.getMetaTitle());
        blog.setMetaDescription(request.getMetaDescription());

        return toResponse(blogRepositoryPort.save(blog));
    }

    @Transactional
    public void deleteBlog(Long id) {
        blogRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found with id: " + id));
        blogRepositoryPort.deleteById(id);
    }

    public List<Category> getPublishedCategories() {
        List<String> displayNames = blogRepositoryPort.findDistinctCategoriesByStatus(Status.PUBLISHED);
        return displayNames.stream()
                .map(this::categoryFromDisplayName)
                .toList();
    }

    private BlogResponse toResponse(Blog blog) {
        return BlogResponse.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .slug(blog.getSlug())
                .excerpt(blog.getExcerpt())
                .content(blog.getContent())
                .category(blog.getCategory() != null ? blog.getCategory().getDisplayName() : null)
                .status(blog.getStatus() != null ? blog.getStatus().getDisplayName() : null)
                .metaTitle(blog.getMetaTitle())
                .metaDescription(blog.getMetaDescription())
                .createdAt(blog.getCreatedAt())
                .updatedAt(blog.getUpdatedAt())
                .publishedAt(blog.getPublishedAt())
                .build();
    }

    private Category categoryFromDisplayName(String displayName) {
        for (Category c : Category.values()) {
            if (c.getDisplayName().equals(displayName)) return c;
        }
        return null;
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
