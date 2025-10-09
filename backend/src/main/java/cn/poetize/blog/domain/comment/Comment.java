package cn.poetize.blog.domain.comment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 评论实体，对应 t_comment 表。
 */
@Entity
@Table(name = "t_comment")
public class Comment {

    /** 评论主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联文章 ID */
    @Column(name = "article_id", nullable = false)
    private Long articleId;

    /** 评论用户 ID */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 父评论 ID */
    @Column(name = "parent_id")
    private Long parentId;

    /** 评论内容 */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /** 审核状态 */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CommentStatus status;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getParentId() {
        return parentId;
    }

    public String getContent() {
        return content;
    }

    public CommentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setStatus(CommentStatus status) {
        this.status = status;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
