package com.project.blogmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.blogmanagement.dto.CreateArticleRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.repository.ArticleRepository;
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
class ArticleControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        articleRepository.deleteAll();
    }

    @Test
    void createArticle_ShouldReturnCreatedArticle_WhenValidRequest() throws Exception {
        // Given
        CreateArticleRequest request = CreateArticleRequest.builder()
                .title("Integration Test Article")
                .content("This is a test article for integration testing")
                .build();

        // When & Then
        mockMvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Integration Test Article")))
                .andExpect(jsonPath("$.content", is("This is a test article for integration testing")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.publicationDate", notNullValue()));
    }

    @Test
    void createArticle_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        CreateArticleRequest request = CreateArticleRequest.builder()
                .title("") // Invalid: empty title
                .content("Valid content")
                .build();

        // When & Then
        mockMvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")));
    }

    @Test
    void getAllArticles_ShouldReturnListOfArticles() throws Exception {
        // Given
        Article article1 = Article.builder()
                .title("First Article")
                .content("First Content")
                .build();
        Article article2 = Article.builder()
                .title("Second Article")
                .content("Second Content")
                .build();
        
        articleRepository.save(article1);
        articleRepository.save(article2);

        // When & Then
        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", anyOf(is("First Article"), is("Second Article"))))
                .andExpect(jsonPath("$[1].title", anyOf(is("First Article"), is("Second Article"))));
    }

    @Test
    void getArticleById_ShouldReturnArticle_WhenArticleExists() throws Exception {
        // Given
        Article article = Article.builder()
                .title("Test Article")
                .content("Test Content")
                .build();
        Article savedArticle = articleRepository.save(article);

        // When & Then
        mockMvc.perform(get("/api/articles/{id}", savedArticle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedArticle.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Test Article")))
                .andExpect(jsonPath("$.content", is("Test Content")));
    }

    @Test
    void getArticleById_ShouldReturnNotFound_WhenArticleDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/articles/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Article not found with ID: 999")));
    }

    @Test
    void updateArticle_ShouldReturnUpdatedArticle_WhenValidRequest() throws Exception {
        // Given
        Article article = Article.builder()
                .title("Original Title")
                .content("Original Content")
                .build();
        Article savedArticle = articleRepository.save(article);

        CreateArticleRequest updateRequest = CreateArticleRequest.builder()
                .title("Updated Title")
                .content("Updated Content")
                .build();

        // When & Then
        mockMvc.perform(put("/api/articles/{id}", savedArticle.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedArticle.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Updated Title")))
                .andExpect(jsonPath("$.content", is("Updated Content")));
    }

    @Test
    void deleteArticle_ShouldReturnNoContent_WhenArticleExists() throws Exception {
        // Given
        Article article = Article.builder()
                .title("Article to Delete")
                .content("Content to Delete")
                .build();
        Article savedArticle = articleRepository.save(article);

        // When & Then
        mockMvc.perform(delete("/api/articles/{id}", savedArticle.getId()))
                .andExpect(status().isNoContent());

        // Verify article is deleted
        mockMvc.perform(get("/api/articles/{id}", savedArticle.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchArticles_ShouldReturnMatchingArticles() throws Exception {
        // Given
        Article article1 = Article.builder()
                .title("Spring Boot Tutorial")
                .content("Learn Spring Boot")
                .build();
        Article article2 = Article.builder()
                .title("Java Basics")
                .content("Introduction to Java programming")
                .build();
        
        articleRepository.save(article1);
        articleRepository.save(article2);

        // When & Then
        mockMvc.perform(get("/api/articles/search")
                        .param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Spring Boot Tutorial")));
    }
}
