package cn.poetize.blog.domain.article;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * 文章与标签关联实体。
 */
@Entity
@Table(name = "t_article_tag")
public class ArticleTag {

    @EmbeddedId
    private ArticleTagId id;

    public ArticleTag() { }

    public ArticleTag(Long articleId, Long tagId) {
        this.id = new ArticleTagId(articleId, tagId);
    }

    public ArticleTagId getId() {
        return id;
    }

    public void setId(ArticleTagId id) {
        this.id = id;
    }

    public Long getArticleId() {
        return id != null ? id.getArticleId() : null;
    }

    public Long getTagId() {
        return id != null ? id.getTagId() : null;
    }
}
