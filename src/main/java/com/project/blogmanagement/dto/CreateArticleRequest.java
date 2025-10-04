package com.project.blogmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new article")
public class CreateArticleRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Schema(description = "Article title", example = "Introduction to Spring Boot", required = true)
    private String title;

    @NotBlank(message = "Content is required")
    @Schema(description = "Article content", example = "Spring Boot is a powerful framework that simplifies Java development...", required = true)
    private String content;
}
