package com.project.blogmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Comment data transfer object")
public class CommentDto {

    @Schema(description = "Comment ID", example = "1")
    private Long id;

    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Comment content must not exceed 1000 characters")
    @Schema(description = "Comment content", example = "Great article! Very informative.")
    private String content;

    @Size(max = 100, message = "Author name must not exceed 100 characters")
    @Schema(description = "Author name", example = "John Doe")
    private String authorName;

    @Schema(description = "Creation date", example = "2023-10-03T10:45:00")
    private LocalDateTime createdAt;

    @Schema(description = "Article ID this comment belongs to", example = "1")
    private Long articleId;
}
