package com.example.springapi.domain.model;

import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Blog {
    private Long id;
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private Category category;
    private Status status;
    private String metaTitle;
    private String metaDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private LocalDateTime deletedAt;
    private String author;

    /**
     * Blog yayına alındığında publishedAt'i set eder.
     * Sadece DRAFT → PUBLISHED geçişinde çalışır.
     */
    public void publish() {
        if (this.status == Status.PUBLISHED) {
            throw new IllegalStateException("Blog is already published");
        }
        this.status = Status.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    /**
     * Blog'u taslağa çeker.
     */
    public void unpublish() {
        if (this.status == Status.DRAFT) {
            throw new IllegalStateException("Blog is already a draft");
        }
        this.status = Status.DRAFT;
    }

    /**
     * Soft delete — deletedAt set eder.
     */
    public void softDelete() {
        if (this.deletedAt != null) {
            throw new IllegalStateException("Blog is already deleted");
        }
        this.deletedAt = LocalDateTime.now();
    }

    /**
     * Soft delete geri al.
     */
    public void restore() {
        this.deletedAt = null;
    }

    /**
     * Silinmiş mi?
     */
    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    /**
     * Yayında mı?
     */
    public boolean isPublished() {
        return this.status == Status.PUBLISHED;
    }
}
