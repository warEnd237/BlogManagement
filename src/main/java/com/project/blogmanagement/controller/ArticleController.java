package com.project.blogmanagement.controller;

import com.project.blogmanagement.dto.ArticleDto;
import com.project.blogmanagement.dto.CreateArticleRequest;
import com.project.blogmanagement.exception.ErrorResponse;
import com.project.blogmanagement.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Articles", description = "Article management operations")
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    @Operation(summary = "Create a new article", description = "Creates a new blog article with title and content")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Article created successfully",
                    content = @Content(schema = @Schema(implementation = ArticleDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleDto> createArticle(
            @Valid @RequestBody CreateArticleRequest request) {
        ArticleDto createdArticle = articleService.createArticle(request);
        return new ResponseEntity<>(createdArticle, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all articles", description = "Retrieves all blog articles ordered by publication date (newest first)")
    @ApiResponse(responseCode = "200", description = "Articles retrieved successfully",
            content = @Content(schema = @Schema(implementation = ArticleDto.class)))
    public ResponseEntity<List<ArticleDto>> getAllArticles() {
        List<ArticleDto> articles = articleService.getAllArticles();
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get article by ID", description = "Retrieves a specific article by its ID including all comments")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Article found",
                    content = @Content(schema = @Schema(implementation = ArticleDto.class))),
            @ApiResponse(responseCode = "404", description = "Article not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleDto> getArticleById(
            @Parameter(description = "Article ID", example = "1")
            @PathVariable Long id) {
        ArticleDto article = articleService.getArticleById(id);
        return ResponseEntity.ok(article);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an article", description = "Updates an existing article's title and content")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Article updated successfully",
                    content = @Content(schema = @Schema(implementation = ArticleDto.class))),
            @ApiResponse(responseCode = "404", description = "Article not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ArticleDto> updateArticle(
            @Parameter(description = "Article ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CreateArticleRequest request) {
        ArticleDto updatedArticle = articleService.updateArticle(id, request);
        return ResponseEntity.ok(updatedArticle);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an article", description = "Deletes an article and all its associated comments")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Article deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Article not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteArticle(
            @Parameter(description = "Article ID", example = "1")
            @PathVariable Long id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search articles", description = "Searches articles by keyword in title or content")
    @ApiResponse(responseCode = "200", description = "Search completed successfully",
            content = @Content(schema = @Schema(implementation = ArticleDto.class)))
    public ResponseEntity<List<ArticleDto>> searchArticles(
            @Parameter(description = "Search keyword", example = "spring boot")
            @RequestParam String keyword) {
        List<ArticleDto> articles = articleService.searchArticles(keyword);
        return ResponseEntity.ok(articles);
    }
}
