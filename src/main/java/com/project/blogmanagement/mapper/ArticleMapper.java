package com.project.blogmanagement.mapper;

import com.project.blogmanagement.dto.ArticleDto;
import com.project.blogmanagement.dto.CreateArticleRequest;
import com.project.blogmanagement.entity.Article;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ArticleMapper {

    private final CommentMapper commentMapper;

    public ArticleMapper(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public ArticleDto toDto(Article article) {
        if (article == null) {
            return null;
        }

        return ArticleDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .publicationDate(article.getPublicationDate())
                .updatedAt(article.getUpdatedAt())
                .comments(article.getComments().stream()
                        .map(commentMapper::toDto)
                        .collect(Collectors.toList()))
                .commentCount(article.getComments().size())
                .build();
    }

    public ArticleDto toDtoWithoutComments(Article article) {
        if (article == null) {
            return null;
        }

        return ArticleDto.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .publicationDate(article.getPublicationDate())
                .updatedAt(article.getUpdatedAt())
                .commentCount(article.getComments().size())
                .build();
    }

    public Article toEntity(CreateArticleRequest request) {
        if (request == null) {
            return null;
        }

        return Article.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .build();
    }

    public void updateEntityFromDto(Article article, CreateArticleRequest request) {
        if (article != null && request != null) {
            article.setTitle(request.getTitle());
            article.setContent(request.getContent());
        }
    }
}
