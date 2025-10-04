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
@Schema(description = "Request to create a new comment")
public class CreateCommentRequest {

    @NotBlank(message = "Content is required")
    @Size(max = 1000, message = "Comment content must not exceed 1000 characters")
    @Schema(description = "Comment content", example = "Great article! Very informative and well-written.", required = true)
    private String content;

    @Size(max = 100, message = "Author name must not exceed 100 characters")
    @Schema(description = "Author name", example = "John Doe")
    private String authorName;
}
