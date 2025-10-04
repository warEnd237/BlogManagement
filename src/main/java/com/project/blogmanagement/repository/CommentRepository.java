package com.project.blogmanagement.repository;

import com.project.blogmanagement.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByArticleIdOrderByCreatedAtDesc(Long articleId);

    @Query("SELECT c FROM Comment c WHERE c.article.id = :articleId AND c.authorName = :authorName ORDER BY c.createdAt DESC")
    List<Comment> findByArticleIdAndAuthorName(@Param("articleId") Long articleId, 
                                               @Param("authorName") String authorName);

    long countByArticleId(Long articleId);
}
