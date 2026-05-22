package com.example.springapi.infrastructure.web;

import com.example.springapi.application.dto.blog.BlogResponse;
import com.example.springapi.application.dto.blog.CreateAndUpdateBlogRequest;
import com.example.springapi.application.service.BlogService;
import com.example.springapi.domain.model.enums.Category;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<Page<BlogResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(blogService.getAllBlogs(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.getBlogById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<BlogResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(blogService.getBlogBySlug(slug));
    }

    @PostMapping
    public ResponseEntity<BlogResponse> create(@Valid @RequestBody CreateAndUpdateBlogRequest request) {
        return ResponseEntity.ok(blogService.createBlog(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogResponse> update(@PathVariable Long id, @Valid @RequestBody CreateAndUpdateBlogRequest request) {
        return ResponseEntity.ok(blogService.updateBlog(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getPublishedCategories() {
        return ResponseEntity.ok(blogService.getPublishedCategories());
    }

    @GetMapping("/enums")
    public ResponseEntity<java.util.Map<String, List<java.util.Map<String, String>>>> getEnums() {
        var categories = java.util.Arrays.stream(Category.values())
                .map(c -> java.util.Map.of("value", c.name(), "label", c.getDisplayName()))
                .toList();
        var statuses = java.util.Arrays.stream(com.example.springapi.domain.model.enums.Status.values())
                .map(s -> java.util.Map.of("value", s.name(), "label", s.getDisplayName()))
                .toList();
        return ResponseEntity.ok(java.util.Map.of("categories", categories, "statuses", statuses));
    }
}
