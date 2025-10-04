package com.project.blogmanagement.service.impl;

import com.project.blogmanagement.dto.ArticleDto;
import com.project.blogmanagement.dto.CreateArticleRequest;
import com.project.blogmanagement.entity.Article;
import com.project.blogmanagement.exception.ResourceNotFoundException;
import com.project.blogmanagement.mapper.ArticleMapper;
import com.project.blogmanagement.repository.ArticleRepository;
import com.project.blogmanagement.service.ArticleService;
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
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;

    @Override
    public ArticleDto createArticle(CreateArticleRequest request) {
        log.info("Creating new article with title: {}", request.getTitle());
        
        Article article = articleMapper.toEntity(request);
        Article savedArticle = articleRepository.save(article);
        
        log.info("Article created successfully with ID: {}", savedArticle.getId());
        return articleMapper.toDtoWithoutComments(savedArticle);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDto getArticleById(Long id) {
        log.info("Fetching article with ID: {}", id);
        
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with ID: " + id));
        
        return articleMapper.toDto(article);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDto> getAllArticles() {
        log.info("Fetching all articles");
        
        List<Article> articles = articleRepository.findAllByOrderByPublicationDateDesc();
        return articles.stream()
                .map(articleMapper::toDtoWithoutComments)
                .collect(Collectors.toList());
    }

    @Override
    public ArticleDto updateArticle(Long id, CreateArticleRequest request) {
        log.info("Updating article with ID: {}", id);
        
        Article existingArticle = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with ID: " + id));
        
        articleMapper.updateEntityFromDto(existingArticle, request);
        Article updatedArticle = articleRepository.save(existingArticle);
        
        log.info("Article updated successfully with ID: {}", updatedArticle.getId());
        return articleMapper.toDtoWithoutComments(updatedArticle);
    }

    @Override
    public void deleteArticle(Long id) {
        log.info("Deleting article with ID: {}", id);
        
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article not found with ID: " + id);
        }
        
        articleRepository.deleteById(id);
        log.info("Article deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDto> searchArticles(String keyword) {
        log.info("Searching articles with keyword: {}", keyword);
        
        List<Article> articles = articleRepository.findByTitleContainingOrContentContaining(keyword);
        return articles.stream()
                .map(articleMapper::toDtoWithoutComments)
                .collect(Collectors.toList());
    }
}
