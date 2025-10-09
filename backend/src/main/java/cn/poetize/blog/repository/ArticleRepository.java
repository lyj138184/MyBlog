package cn.poetize.blog.repository;

import cn.poetize.blog.domain.article.Article;
import cn.poetize.blog.domain.article.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByStatusAndIsTopTrueOrderByPublishTimeDesc(ArticleStatus status, Pageable pageable);

    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);

    long countByStatus(ArticleStatus status);

    @Query("select coalesce(sum(a.views), 0) from Article a where a.status = :status")
    long sumViewsByStatus(@Param("status") ArticleStatus status);

    @Modifying
    @Query("update Article a set a.views = coalesce(a.views, 0) + :delta where a.id = :id")
    void incrementViews(@Param("id") Long id, @Param("delta") long delta);

    Page<Article> findByStatusAndCategoryId(ArticleStatus status, Long categoryId, Pageable pageable);

    List<Article> findByStatusOrderByPublishTimeDesc(ArticleStatus status);

    @Query(value = "select distinct a from Article a join ArticleTag at on a.id = at.id.articleId " +
            "where a.status = :status and at.id.tagId = :tagId",
            countQuery = "select count(distinct a) from Article a join ArticleTag at on a.id = at.id.articleId " +
                    "where a.status = :status and at.id.tagId = :tagId")
    Page<Article> findByStatusAndTagId(@Param("status") ArticleStatus status,
                                       @Param("tagId") Long tagId,
                                       Pageable pageable);

    @Query(value = "select distinct a from Article a join ArticleTag at on a.id = at.id.articleId " +
            "where a.status = :status and a.categoryId = :categoryId and at.id.tagId = :tagId",
            countQuery = "select count(distinct a) from Article a join ArticleTag at on a.id = at.id.articleId " +
                    "where a.status = :status and a.categoryId = :categoryId and at.id.tagId = :tagId")
    Page<Article> findByStatusAndCategoryIdAndTagId(@Param("status") ArticleStatus status,
                                                    @Param("categoryId") Long categoryId,
                                                    @Param("tagId") Long tagId,
                                                    Pageable pageable);

    @Query("select a from Article a where a.status = :status and (" +
            "lower(a.title) like lower(concat('%', :keyword, '%')) or " +
            "lower(a.summary) like lower(concat('%', :keyword, '%')) or " +
            "lower(a.content) like lower(concat('%', :keyword, '%')))")
    Page<Article> searchByKeyword(@Param("status") ArticleStatus status,
                                  @Param("keyword") String keyword,
                                  Pageable pageable);
}
