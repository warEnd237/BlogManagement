package com.project.blogmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Article data transfer object")
public class ArticleDto {

    @Schema(description = "Article ID", example = "1")
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Schema(description = "Article title", example = "Introduction to Spring Boot")
    private String title;

    @NotBlank(message = "Content is required")
    @Schema(description = "Article content", example = "Spring Boot is a powerful framework...")
    private String content;

    @Schema(description = "Publication date", example = "2023-10-03T10:30:00")
    private LocalDateTime publicationDate;

    @Schema(description = "Last update date", example = "2023-10-03T11:00:00")
    private LocalDateTime updatedAt;

    @Schema(description = "List of comments")
    private List<CommentDto> comments;

    @Schema(description = "Number of comments", example = "5")
    private Integer commentCount;
}
