package com.project.blogmanagement.mapper;

import com.project.blogmanagement.dto.CommentDto;
import com.project.blogmanagement.dto.CreateCommentRequest;
import com.project.blogmanagement.entity.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentDto toDto(Comment comment) {
        if (comment == null) {
            return null;
        }

        return CommentDto.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getAuthorName())
                .createdAt(comment.getCreatedAt())
                .articleId(comment.getArticle() != null ? comment.getArticle().getId() : null)
                .build();
    }

    public Comment toEntity(CreateCommentRequest request) {
        if (request == null) {
            return null;
        }

        return Comment.builder()
                .content(request.getContent())
                .authorName(request.getAuthorName())
                .build();
    }
}
