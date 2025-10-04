package com.project.blogmanagement.service;

import com.project.blogmanagement.dto.ArticleDto;
import com.project.blogmanagement.dto.CreateArticleRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.exception.ResourceNotFoundException;
import com.project.blogmanagement.mapper.ArticleMapper;
import com.project.blogmanagement.repository.ArticleRepository;
import com.project.blogmanagement.service.impl.ArticleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ArticleMapper articleMapper;

    @InjectMocks
    private ArticleServiceImpl articleService;

    private Article testArticle;
    private ArticleDto testArticleDto;
    private CreateArticleRequest createRequest;

    @BeforeEach
    void setUp() {
        testArticle = Article.builder()
                .id(1L)
                .title("Test Article")
                .content("Test Content")
                .publicationDate(LocalDateTime.now())
                .build();

        testArticleDto = ArticleDto.builder()
                .id(1L)
                .title("Test Article")
                .content("Test Content")
                .publicationDate(LocalDateTime.now())
                .commentCount(0)
                .build();

        createRequest = CreateArticleRequest.builder()
                .title("Test Article")
                .content("Test Content")
                .build();
    }

    @Test
    void createArticle_ShouldReturnArticleDto_WhenValidRequest() {
        // Given
        when(articleMapper.toEntity(createRequest)).thenReturn(testArticle);
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);
        when(articleMapper.toDtoWithoutComments(testArticle)).thenReturn(testArticleDto);

        // When
        ArticleDto result = articleService.createArticle(createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Article");
        assertThat(result.getContent()).isEqualTo("Test Content");
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void getArticleById_ShouldReturnArticleDto_WhenArticleExists() {
        // Given
        when(articleRepository.findById(1L)).thenReturn(Optional.of(testArticle));
        when(articleMapper.toDto(testArticle)).thenReturn(testArticleDto);

        // When
        ArticleDto result = articleService.getArticleById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(articleRepository).findById(1L);
    }

    @Test
    void getArticleById_ShouldThrowException_WhenArticleNotFound() {
        // Given
        when(articleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> articleService.getArticleById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Article not found with ID: 1");
    }

    @Test
    void getAllArticles_ShouldReturnListOfArticles() {
        // Given
        List<Article> articles = Arrays.asList(testArticle);
        when(articleRepository.findAllByOrderByPublicationDateDesc()).thenReturn(articles);
        when(articleMapper.toDtoWithoutComments(testArticle)).thenReturn(testArticleDto);

        // When
        List<ArticleDto> result = articleService.getAllArticles();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Article");
        verify(articleRepository).findAllByOrderByPublicationDateDesc();
    }

    @Test
    void updateArticle_ShouldReturnUpdatedArticle_WhenArticleExists() {
        // Given
        CreateArticleRequest updateRequest = CreateArticleRequest.builder()
                .title("Updated Title")
                .content("Updated Content")
                .build();

        when(articleRepository.findById(1L)).thenReturn(Optional.of(testArticle));
        when(articleRepository.save(any(Article.class))).thenReturn(testArticle);
        when(articleMapper.toDtoWithoutComments(testArticle)).thenReturn(testArticleDto);

        // When
        ArticleDto result = articleService.updateArticle(1L, updateRequest);

        // Then
        assertThat(result).isNotNull();
        verify(articleMapper).updateEntityFromDto(testArticle, updateRequest);
        verify(articleRepository).save(testArticle);
    }

    @Test
    void updateArticle_ShouldThrowException_WhenArticleNotFound() {
        // Given
        when(articleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> articleService.updateArticle(1L, createRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Article not found with ID: 1");
    }

    @Test
    void deleteArticle_ShouldDeleteArticle_WhenArticleExists() {
        // Given
        when(articleRepository.existsById(1L)).thenReturn(true);

        // When
        articleService.deleteArticle(1L);

        // Then
        verify(articleRepository).deleteById(1L);
    }

    @Test
    void deleteArticle_ShouldThrowException_WhenArticleNotFound() {
        // Given
        when(articleRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> articleService.deleteArticle(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Article not found with ID: 1");
    }

    @Test
    void searchArticles_ShouldReturnMatchingArticles() {
        // Given
        String keyword = "test";
        List<Article> articles = Arrays.asList(testArticle);
        when(articleRepository.findByTitleContainingOrContentContaining(keyword)).thenReturn(articles);
        when(articleMapper.toDtoWithoutComments(testArticle)).thenReturn(testArticleDto);

        // When
        List<ArticleDto> result = articleService.searchArticles(keyword);

        // Then
        assertThat(result).hasSize(1);
        verify(articleRepository).findByTitleContainingOrContentContaining(keyword);
    }
}
