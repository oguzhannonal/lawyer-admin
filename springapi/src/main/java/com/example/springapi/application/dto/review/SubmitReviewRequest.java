package com.example.springapi.application.dto.review;

import com.example.springapi.domain.model.enums.ReviewStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitReviewRequest {
    @NotNull(message = "Isim bos olamaz")
    private String name;
    @NotNull(message = "Yorum bos olamaz")
    private String comment;

    @Builder.Default
    private ReviewStatus status = ReviewStatus.PENDING;
    private String ipAddress;
    @NotNull(message = "Rating bos olamaz")
    @DecimalMax(value = "5.0", message = "Rating 5'ten fazla olamaz")
    @DecimalMin(value = "0.0", message = "Rating 0'dan az olamaz")
    private int rating;
}
