package com.project.blogmanagement.repository;

import com.project.blogmanagement.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    @Query("SELECT a FROM Article a WHERE a.title LIKE %:keyword% OR a.content LIKE %:keyword%")
    List<Article> findByTitleContainingOrContentContaining(@Param("keyword") String keyword);

    @Query("SELECT a FROM Article a WHERE a.publicationDate BETWEEN :startDate AND :endDate ORDER BY a.publicationDate DESC")
    List<Article> findByPublicationDateBetween(@Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);

    List<Article> findAllByOrderByPublicationDateDesc();
}
