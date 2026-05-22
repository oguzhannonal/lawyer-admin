package com.example.springapi.infrastructure.persistence.adapter;

import com.example.springapi.domain.model.Blog;
import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import com.example.springapi.infrastructure.persistence.entity.BlogEntity;
import com.example.springapi.infrastructure.persistence.mapper.BlogEntityMapper;
import com.example.springapi.infrastructure.persistence.repository.BlogJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Import({BlogRepositoryAdapter.class, BlogRepositoryAdapterTest.TestMapperConfig.class})
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class BlogRepositoryAdapterTest {

    static class TestMapperConfig {
        @Bean
        public BlogEntityMapper blogEntityMapper() {
            return new BlogEntityMapper() {
                @Override
                public BlogEntity toEntity(Blog blog) {
                    BlogEntity e = new BlogEntity();
                    e.setId(blog.getId());
                    e.setTitle(blog.getTitle());
                    e.setSlug(blog.getSlug());
                    e.setExcerpt(blog.getExcerpt());
                    e.setContent(blog.getContent());
                    e.setCategory(blog.getCategory());
                    e.setStatus(blog.getStatus());
                    e.setMetaTitle(blog.getMetaTitle());
                    e.setMetaDescription(blog.getMetaDescription());
                    e.setCreatedAt(blog.getCreatedAt());
                    e.setUpdatedAt(blog.getUpdatedAt());
                    e.setPublishedAt(blog.getPublishedAt());
                    e.setDeletedAt(blog.getDeletedAt());
                    e.setAuthor(blog.getAuthor());
                    return e;
                }

                @Override
                public Blog toDomain(BlogEntity e) {
                    return Blog.builder()
                            .id(e.getId())
                            .title(e.getTitle())
                            .slug(e.getSlug())
                            .excerpt(e.getExcerpt())
                            .content(e.getContent())
                            .category(e.getCategory())
                            .status(e.getStatus())
                            .metaTitle(e.getMetaTitle())
                            .metaDescription(e.getMetaDescription())
                            .createdAt(e.getCreatedAt())
                            .updatedAt(e.getUpdatedAt())
                            .publishedAt(e.getPublishedAt())
                            .deletedAt(e.getDeletedAt())
                            .author(e.getAuthor())
                            .build();
                }
            };
        }
    }

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BlogRepositoryAdapter blogRepositoryAdapter;

    @Test
    void save_shouldPersistAndReturnBlog() {
        Blog blog = Blog.builder()
                .title("Test Blog")
                .slug("test-blog")
                .content("<p>Content</p>")
                .category(Category.CEZA_HUKUKU)
                .status(Status.PUBLISHED)
                .author("admin")
                .build();

        Blog saved = blogRepositoryAdapter.save(blog);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Test Blog");
        assertThat(saved.getCategory()).isEqualTo(Category.CEZA_HUKUKU);
    }

    @Test
    void findById_shouldReturnBlog() {
        Blog blog = Blog.builder()
                .title("Find Test")
                .slug("find-test")
                .content("Content")
                .category(Category.MEDENI_HUKUK)
                .status(Status.DRAFT)
                .build();

        Blog saved = blogRepositoryAdapter.save(blog);
        Optional<Blog> found = blogRepositoryAdapter.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Find Test");
    }

    @Test
    void findBySlug_shouldReturnBlog() {
        Blog blog = Blog.builder()
                .title("Slug Test")
                .slug("slug-test")
                .content("Content")
                .category(Category.BORCLAR_HUKUKU)
                .status(Status.PUBLISHED)
                .build();

        blogRepositoryAdapter.save(blog);
        Optional<Blog> found = blogRepositoryAdapter.findBySlug("slug-test");

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Slug Test");
    }

    @Test
    void findAll_shouldReturnPagedResults() {
        for (int i = 0; i < 5; i++) {
            blogRepositoryAdapter.save(Blog.builder()
                    .title("Blog " + i)
                    .slug("blog-" + i)
                    .content("Content")
                    .category(Category.CEZA_HUKUKU)
                    .status(Status.PUBLISHED)
                    .build());
        }

        Page<Blog> page = blogRepositoryAdapter.findAll(PageRequest.of(0, 3));

        assertThat(page.getContent()).hasSize(3);
        assertThat(page.getTotalElements()).isEqualTo(5);
    }

    @Test
    void deleteById_shouldRemoveBlog() {
        Blog blog = blogRepositoryAdapter.save(Blog.builder()
                .title("Delete Test")
                .slug("delete-test")
                .content("Content")
                .category(Category.CEZA_HUKUKU)
                .status(Status.DRAFT)
                .build());

        blogRepositoryAdapter.deleteById(blog.getId());
        Optional<Blog> found = blogRepositoryAdapter.findById(blog.getId());

        assertThat(found).isEmpty();
    }
}
