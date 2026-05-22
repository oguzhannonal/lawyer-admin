package com.example.springapi.application.dto.blog;

import com.example.springapi.domain.model.enums.Category;
import com.example.springapi.domain.model.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAndUpdateBlogRequest {
    @NotBlank(message = "Title bos olamaz")
    private String title;
    @NotBlank(message = "Content bos olamaz")
    private String content;
    private String excerpt;
    @NotNull(message = "Category bos olamaz")
    private Category category;
    @NotNull(message = "Status bos olamaz")
    private Status status;
    private String metaTitle;
    private String metaDescription;
}
