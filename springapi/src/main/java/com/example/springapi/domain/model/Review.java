package com.example.springapi.domain.model;

import com.example.springapi.domain.model.enums.ReviewStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {
    private Long id;
    private String name;
    private String comment;
    private Integer rating;
    @Builder.Default
    private ReviewStatus status = ReviewStatus.PENDING;
    private String ipAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    /**
     * Review'u onayla.
     */
    public void approve() {
        if (this.status == ReviewStatus.APPROVED) {
            throw new IllegalStateException("Review is already approved");
        }
        this.status = ReviewStatus.APPROVED;
    }

    /**
     * Review'u reddet.
     */
    public void reject() {
        if (this.status == ReviewStatus.REJECTED) {
            throw new IllegalStateException("Review is already rejected");
        }
        this.status = ReviewStatus.REJECTED;
    }

    /**
     * Onaylı mı?
     */
    public boolean isApproved() {
        return this.status == ReviewStatus.APPROVED;
    }

    /**
     * Beklemede mi?
     */
    public boolean isPending() {
        return this.status == ReviewStatus.PENDING;
    }
}
