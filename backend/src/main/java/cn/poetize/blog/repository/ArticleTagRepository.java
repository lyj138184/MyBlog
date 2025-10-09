package cn.poetize.blog.repository;

import cn.poetize.blog.domain.article.ArticleTag;
import cn.poetize.blog.domain.article.ArticleTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleTagRepository extends JpaRepository<ArticleTag, ArticleTagId> {

    @Modifying
    @Query("delete from ArticleTag at where at.id.articleId = :articleId")
    void deleteByArticleId(@Param("articleId") Long articleId);

    @Query("select at.id.articleId as articleId, t.id as tagId, t.name as tagName " +
            "from ArticleTag at join Tag t on at.id.tagId = t.id where at.id.articleId in :articleIds")
    List<ArticleTagProjection> findTagsByArticleIds(@Param("articleIds") List<Long> articleIds);

    interface ArticleTagProjection {
        Long getArticleId();

        Long getTagId();

        String getTagName();
    }
}
