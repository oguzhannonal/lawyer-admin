package com.example.springapi.application.service;

import com.example.springapi.application.dto.blog.BlogResponse;
import com.example.springapi.application.dto.blog.CreateAndUpdateBlogRequest;
import com.example.springapi.application.port.out.BlogRepositoryPort;
import com.example.springapi.domain.model.Blog;
import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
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
class BlogServiceTest {

    @Mock
    private BlogRepositoryPort blogRepositoryPort;

    private BlogService blogService;

    @BeforeEach
    void setUp() {
        blogService = new BlogService(blogRepositoryPort);
    }

    @Test
    void getBlogById_shouldReturnBlog_whenExists() {
        Blog blog = Blog.builder()
                .id(1L)
                .title("Test Blog")
                .slug("test-blog")
                .category(Category.CEZA_HUKUKU)
                .status(Status.PUBLISHED)
                .createdAt(LocalDateTime.now())
                .build();

        when(blogRepositoryPort.findById(1L)).thenReturn(Optional.of(blog));

        BlogResponse response = blogService.getBlogById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Test Blog");
        assertThat(response.getCategory()).isEqualTo("Ceza Hukuku");
        assertThat(response.getStatus()).isEqualTo("Published");
    }

    @Test
    void getBlogById_shouldThrow_whenNotFound() {
        when(blogRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> blogService.getBlogById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Blog not found");
    }

    @Test
    void getBlogBySlug_shouldReturnBlog_whenExists() {
        Blog blog = Blog.builder()
                .id(1L)
                .title("Test Blog")
                .slug("test-blog")
                .category(Category.CEZA_HUKUKU)
                .status(Status.PUBLISHED)
                .build();

        when(blogRepositoryPort.findBySlug("test-blog")).thenReturn(Optional.of(blog));

        BlogResponse response = blogService.getBlogBySlug("test-blog");

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getSlug()).isEqualTo("test-blog");
    }

    @Test
    void getBlogBySlug_shouldThrow_whenNotFound() {
        when(blogRepositoryPort.findBySlug("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> blogService.getBlogBySlug("nonexistent"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Blog not found with slug");
    }

    @Test
    void createBlog_shouldGenerateSlug() {
        CreateAndUpdateBlogRequest request = CreateAndUpdateBlogRequest.builder()
                .title("My New Blog Post!")
                .content("Content here")
                .category(Category.MEDENI_HUKUK)
                .status(Status.DRAFT)
                .build();

        Blog saved = Blog.builder()
                .id(1L)
                .title("My New Blog Post!")
                .slug("my-new-blog-post")
                .content("Content here")
                .category(Category.MEDENI_HUKUK)
                .status(Status.DRAFT)
                .createdAt(LocalDateTime.now())
                .build();

        when(blogRepositoryPort.save(any(Blog.class))).thenReturn(saved);

        BlogResponse response = blogService.createBlog(request);

        assertThat(response.getSlug()).isEqualTo("my-new-blog-post");
        verify(blogRepositoryPort).save(argThat(b ->
                b.getSlug().equals("my-new-blog-post")
        ));
    }

    @Test
    void updateBlog_shouldUpdateFields() {
        Blog existing = Blog.builder()
                .id(1L)
                .title("Old Title")
                .slug("old-title")
                .category(Category.CEZA_HUKUKU)
                .status(Status.DRAFT)
                .build();

        CreateAndUpdateBlogRequest request = CreateAndUpdateBlogRequest.builder()
                .title("Updated Title")
                .content("New content")
                .category(Category.MEDENI_HUKUK)
                .status(Status.PUBLISHED)
                .build();

        Blog updated = Blog.builder()
                .id(1L)
                .title("Updated Title")
                .slug("updated-title")
                .content("New content")
                .category(Category.MEDENI_HUKUK)
                .status(Status.PUBLISHED)
                .build();

        when(blogRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
        when(blogRepositoryPort.save(any(Blog.class))).thenReturn(updated);

        BlogResponse response = blogService.updateBlog(1L, request);

        assertThat(response.getTitle()).isEqualTo("Updated Title");
        verify(blogRepositoryPort).save(argThat(b ->
                b.getTitle().equals("Updated Title") &&
                b.getCategory() == Category.MEDENI_HUKUK
        ));
    }

    @Test
    void deleteBlog_shouldDelete_whenExists() {
        Blog existing = Blog.builder().id(1L).title("Test").build();
        when(blogRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));

        blogService.deleteBlog(1L);

        verify(blogRepositoryPort).deleteById(1L);
    }

    @Test
    void deleteBlog_shouldThrow_whenNotFound() {
        when(blogRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> blogService.deleteBlog(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Blog not found");
    }

    @Test
    void getAllBlogs_shouldReturnPagedResults() {
        Blog b1 = Blog.builder().id(1L).title("Blog 1").category(Category.CEZA_HUKUKU).status(Status.PUBLISHED).build();
        Blog b2 = Blog.builder().id(2L).title("Blog 2").category(Category.MEDENI_HUKUK).status(Status.DRAFT).build();

        Page<Blog> page = new PageImpl<>(List.of(b1, b2));
        when(blogRepositoryPort.findAll(any(PageRequest.class))).thenReturn(page);

        Page<BlogResponse> result = blogService.getAllBlogs(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Blog 1");
    }

    @Test
    void getPublishedCategories_shouldReturnCategories() {
        when(blogRepositoryPort.findDistinctCategoriesByStatus(Status.PUBLISHED))
                .thenReturn(List.of("Ceza Hukuku", "Medeni Hukuk"));

        List<Category> categories = blogService.getPublishedCategories();

        assertThat(categories).hasSize(2);
        assertThat(categories.get(0)).isEqualTo(Category.CEZA_HUKUKU);
        assertThat(categories.get(1)).isEqualTo(Category.MEDENI_HUKUK);
    }

    @Test
    void toResponse_shouldHandleNullCategoryAndStatus() {
        Blog blog = Blog.builder()
                .id(1L)
                .title("Test")
                .category(null)
                .status(null)
                .build();

        when(blogRepositoryPort.findById(1L)).thenReturn(Optional.of(blog));

        BlogResponse response = blogService.getBlogById(1L);

        assertThat(response.getCategory()).isNull();
        assertThat(response.getStatus()).isNull();
    }
}
