package com.project.blogmanagement.service;

import com.project.blogmanagement.dto.CommentDto;
import com.project.blogmanagement.dto.CreateCommentRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.entity.Comment;
import com.project.blogmanagement.exception.ResourceNotFoundException;
import com.project.blogmanagement.mapper.CommentMapper;
import com.project.blogmanagement.repository.ArticleRepository;
import com.project.blogmanagement.repository.CommentRepository;
import com.project.blogmanagement.service.impl.CommentServiceImpl;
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
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Article testArticle;
    private Comment testComment;
    private CommentDto testCommentDto;
    private CreateCommentRequest createRequest;

    @BeforeEach
    void setUp() {
        testArticle = Article.builder()
                .id(1L)
                .title("Test Article")
                .content("Test Content")
                .build();

        testComment = Comment.builder()
                .id(1L)
                .content("Test Comment")
                .authorName("John Doe")
                .createdAt(LocalDateTime.now())
                .article(testArticle)
                .build();

        testCommentDto = CommentDto.builder()
                .id(1L)
                .content("Test Comment")
                .authorName("John Doe")
                .createdAt(LocalDateTime.now())
                .articleId(1L)
                .build();

        createRequest = CreateCommentRequest.builder()
                .content("Test Comment")
                .authorName("John Doe")
                .build();
    }

    @Test
    void addComment_ShouldReturnCommentDto_WhenValidRequest() {
        // Given
        when(articleRepository.findById(1L)).thenReturn(Optional.of(testArticle));
        when(commentMapper.toEntity(createRequest)).thenReturn(testComment);
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);
        when(commentMapper.toDto(testComment)).thenReturn(testCommentDto);

        // When
        CommentDto result = commentService.addComment(1L, createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo("Test Comment");
        assertThat(result.getAuthorName()).isEqualTo("John Doe");
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addComment_ShouldThrowException_WhenArticleNotFound() {
        // Given
        when(articleRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> commentService.addComment(1L, createRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Article not found with ID: 1");
    }

    @Test
    void getCommentsByArticleId_ShouldReturnComments_WhenArticleExists() {
        // Given
        List<Comment> comments = Arrays.asList(testComment);
        when(articleRepository.existsById(1L)).thenReturn(true);
        when(commentRepository.findByArticleIdOrderByCreatedAtDesc(1L)).thenReturn(comments);
        when(commentMapper.toDto(testComment)).thenReturn(testCommentDto);

        // When
        List<CommentDto> result = commentService.getCommentsByArticleId(1L);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getContent()).isEqualTo("Test Comment");
        verify(commentRepository).findByArticleIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void getCommentsByArticleId_ShouldThrowException_WhenArticleNotFound() {
        // Given
        when(articleRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> commentService.getCommentsByArticleId(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Article not found with ID: 1");
    }

    @Test
    void getCommentById_ShouldReturnCommentDto_WhenCommentExists() {
        // Given
        when(commentRepository.findById(1L)).thenReturn(Optional.of(testComment));
        when(commentMapper.toDto(testComment)).thenReturn(testCommentDto);

        // When
        CommentDto result = commentService.getCommentById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(commentRepository).findById(1L);
    }

    @Test
    void getCommentById_ShouldThrowException_WhenCommentNotFound() {
        // Given
        when(commentRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> commentService.getCommentById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment not found with ID: 1");
    }

    @Test
    void deleteComment_ShouldDeleteComment_WhenCommentExists() {
        // Given
        when(commentRepository.existsById(1L)).thenReturn(true);

        // When
        commentService.deleteComment(1L);

        // Then
        verify(commentRepository).deleteById(1L);
    }

    @Test
    void deleteComment_ShouldThrowException_WhenCommentNotFound() {
        // Given
        when(commentRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> commentService.deleteComment(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Comment not found with ID: 1");
    }
}
