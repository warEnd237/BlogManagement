package com.project.blogmanagement.service;

import com.project.blogmanagement.dto.CommentDto;
import com.project.blogmanagement.dto.CreateCommentRequest;

import java.util.List;

public interface CommentService {

    CommentDto addComment(Long articleId, CreateCommentRequest request);

    List<CommentDto> getCommentsByArticleId(Long articleId);

    CommentDto getCommentById(Long commentId);

    void deleteComment(Long commentId);
}
