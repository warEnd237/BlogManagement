package com.project.blogmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.blogmanagement.dto.CreateCommentRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.entity.Comment;
import com.project.blogmanagement.repository.ArticleRepository;
import com.project.blogmanagement.repository.CommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class CommentControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private Article testArticle;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        commentRepository.deleteAll();
        articleRepository.deleteAll();
        
        // Create a test article
        testArticle = Article.builder()
                .title("Test Article for Comments")
                .content("This article is for testing comments")
                .build();
        testArticle = articleRepository.save(testArticle);
    }

    @Test
    void addComment_ShouldReturnCreatedComment_WhenValidRequest() throws Exception {
        // Given
        CreateCommentRequest request = CreateCommentRequest.builder()
                .content("This is a great article!")
                .authorName("John Doe")
                .build();

        // When & Then
        mockMvc.perform(post("/api/articles/{articleId}/comments", testArticle.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content", is("This is a great article!")))
                .andExpect(jsonPath("$.authorName", is("John Doe")))
                .andExpect(jsonPath("$.articleId", is(testArticle.getId().intValue())))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void addComment_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        CreateCommentRequest request = CreateCommentRequest.builder()
                .content("") // Invalid: empty content
                .authorName("John Doe")
                .build();

        // When & Then
        mockMvc.perform(post("/api/articles/{articleId}/comments", testArticle.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")));
    }

    @Test
    void addComment_ShouldReturnNotFound_WhenArticleDoesNotExist() throws Exception {
        // Given
        CreateCommentRequest request = CreateCommentRequest.builder()
                .content("Great article!")
                .authorName("John Doe")
                .build();

        // When & Then
        mockMvc.perform(post("/api/articles/{articleId}/comments", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Article not found with ID: 999")));
    }

    @Test
    void getCommentsByArticleId_ShouldReturnComments_WhenCommentsExist() throws Exception {
        // Given
        Comment comment1 = Comment.builder()
                .content("First comment")
                .authorName("Alice")
                .article(testArticle)
                .build();
        Comment comment2 = Comment.builder()
                .content("Second comment")
                .authorName("Bob")
                .article(testArticle)
                .build();
        
        commentRepository.save(comment1);
        commentRepository.save(comment2);

        // When & Then
        mockMvc.perform(get("/api/articles/{articleId}/comments", testArticle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].content", containsInAnyOrder("First comment", "Second comment")))
                .andExpect(jsonPath("$[*].authorName", containsInAnyOrder("Alice", "Bob")));
    }

    @Test
    void getCommentsByArticleId_ShouldReturnNotFound_WhenArticleDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/articles/{articleId}/comments", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Article not found with ID: 999")));
    }

    @Test
    void getCommentById_ShouldReturnComment_WhenCommentExists() throws Exception {
        // Given
        Comment comment = Comment.builder()
                .content("Test comment")
                .authorName("Test Author")
                .article(testArticle)
                .build();
        Comment savedComment = commentRepository.save(comment);

        // When & Then
        mockMvc.perform(get("/api/comments/{commentId}", savedComment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedComment.getId().intValue())))
                .andExpect(jsonPath("$.content", is("Test comment")))
                .andExpect(jsonPath("$.authorName", is("Test Author")))
                .andExpect(jsonPath("$.articleId", is(testArticle.getId().intValue())));
    }

    @Test
    void getCommentById_ShouldReturnNotFound_WhenCommentDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/comments/{commentId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Comment not found with ID: 999")));
    }

    @Test
    void deleteComment_ShouldReturnNoContent_WhenCommentExists() throws Exception {
        // Given
        Comment comment = Comment.builder()
                .content("Comment to delete")
                .authorName("Test Author")
                .article(testArticle)
                .build();
        Comment savedComment = commentRepository.save(comment);

        // When & Then
        mockMvc.perform(delete("/api/comments/{commentId}", savedComment.getId()))
                .andExpect(status().isNoContent());

        // Verify comment is deleted
        mockMvc.perform(get("/api/comments/{commentId}", savedComment.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteComment_ShouldReturnNotFound_WhenCommentDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/comments/{commentId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Comment not found with ID: 999")));
    }
}
