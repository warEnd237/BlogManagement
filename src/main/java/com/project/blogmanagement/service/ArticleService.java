package com.project.blogmanagement.service;

import com.project.blogmanagement.dto.ArticleDto;
import com.project.blogmanagement.dto.CreateArticleRequest;

import java.util.List;

public interface ArticleService {

    ArticleDto createArticle(CreateArticleRequest request);

    ArticleDto getArticleById(Long id);

    List<ArticleDto> getAllArticles();

    ArticleDto updateArticle(Long id, CreateArticleRequest request);

    void deleteArticle(Long id);

    List<ArticleDto> searchArticles(String keyword);
}
