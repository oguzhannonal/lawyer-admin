package com.example.springapi.infrastructure.persistence.entity;

import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "blogs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class BlogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String slug;

    private String excerpt;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private Category category;

    @Column(nullable = false)
    private Status status;

    private String metaTitle;

    private String metaDescription;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;

    private LocalDateTime deletedAt;

    @Column(name = "author")
    private String author;

    @Transient
    private String previousContent;

    @PostLoad
    public void postLoad() {
        this.previousContent = this.content;
    }

    @PrePersist
    public void prePersist() {
        if (this.slug == null) {
            this.slug = this.title;
        }
        if (this.excerpt == null && this.content != null) {
            this.excerpt = generateExcerpt(this.content);
        }
    }

    @PreUpdate
    public void preUpdate() {
        if (this.content != null && !this.content.equals(this.previousContent)) {
            this.excerpt = generateExcerpt(this.content);
            this.previousContent = this.content;
        }
    }

    private String generateExcerpt(String content) {
        if (content == null) return null;
        String plain = Jsoup.parse(content).text();
        int len = Math.min(100, plain.length());
        String ex = plain.substring(0, len);
        if (plain.length() > len) ex += "...";
        return ex;
    }
}
