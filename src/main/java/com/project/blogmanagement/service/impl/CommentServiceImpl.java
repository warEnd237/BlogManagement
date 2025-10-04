package com.project.blogmanagement.service.impl;

import com.project.blogmanagement.dto.CommentDto;
import com.project.blogmanagement.dto.CreateCommentRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.entity.Comment;
import com.project.blogmanagement.exception.ResourceNotFoundException;
import com.project.blogmanagement.mapper.CommentMapper;
import com.project.blogmanagement.repository.ArticleRepository;
import com.project.blogmanagement.repository.CommentRepository;
import com.project.blogmanagement.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final CommentMapper commentMapper;

    @Override
    public CommentDto addComment(Long articleId, CreateCommentRequest request) {
        log.info("Adding comment to article with ID: {}", articleId);
        
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with ID: " + articleId));
        
        Comment comment = commentMapper.toEntity(request);
        comment.setArticle(article);
        
        Comment savedComment = commentRepository.save(comment);
        
        log.info("Comment added successfully with ID: {}", savedComment.getId());
        return commentMapper.toDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> getCommentsByArticleId(Long articleId) {
        log.info("Fetching comments for article with ID: {}", articleId);
        
        if (!articleRepository.existsById(articleId)) {
            throw new ResourceNotFoundException("Article not found with ID: " + articleId);
        }
        
        List<Comment> comments = commentRepository.findByArticleIdOrderByCreatedAtDesc(articleId);
        return comments.stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CommentDto getCommentById(Long commentId) {
        log.info("Fetching comment with ID: {}", commentId);
        
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));
        
        return commentMapper.toDto(comment);
    }

    @Override
    public void deleteComment(Long commentId) {
        log.info("Deleting comment with ID: {}", commentId);
        
        if (!commentRepository.existsById(commentId)) {
            throw new ResourceNotFoundException("Comment not found with ID: " + commentId);
        }
        
        commentRepository.deleteById(commentId);
        log.info("Comment deleted successfully with ID: {}", commentId);
    }
}
