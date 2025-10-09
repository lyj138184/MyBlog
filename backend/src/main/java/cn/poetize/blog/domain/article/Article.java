package cn.poetize.blog.domain.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import java.time.LocalDateTime;

/**
 * 文章实体，对应 t_article 表，记录文章元数据与内容。
 */
@Entity
@Table(name = "t_article")
public class Article {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 文章标题 */
    private String title;

    /** 正文 Markdown 内容 */
    @Column(columnDefinition = "MEDIUMTEXT")
    private String content;

    /** 摘要 */
    @Column(columnDefinition = "TEXT")
    private String summary;

    /** 封面图地址 */
    @Column(name = "cover_image")
    private String coverImage;

    /** 作者 ID */
    @Column(name = "author_id", nullable = false)
    private Long authorId;

    /** 分类 ID */
    @Column(name = "category_id")
    private Long categoryId;

    /** 发布状态 */
    @Enumerated(EnumType.STRING)
    private ArticleStatus status;

    /** 阅读量 */
    private Long views;

    /** 点赞量 */
    private Long likes;

    /** 是否置顶 */
    @Column(name = "is_top")
    private Boolean isTop;

    /** 是否允许评论 */
    @Column(name = "allow_comment")
    private Boolean allowComment;

    /** 发布时间 */
    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 最近更新时间 */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getSummary() {
        return summary;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public ArticleStatus getStatus() {
        return status;
    }

    public Long getViews() {
        return views;
    }

    public Long getLikes() {
        return likes;
    }

    public Boolean getIsTop() {
        return isTop;
    }

    public Boolean getAllowComment() {
        return allowComment;
    }

    public LocalDateTime getPublishTime() {
        return publishTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public void setStatus(ArticleStatus status) {
        this.status = status;
    }

    public void setViews(Long views) {
        this.views = views;
    }

    public void setLikes(Long likes) {
        this.likes = likes;
    }

    public void setIsTop(Boolean isTop) {
        this.isTop = isTop;
    }

    public void setAllowComment(Boolean allowComment) {
        this.allowComment = allowComment;
    }

    public void setPublishTime(LocalDateTime publishTime) {
        this.publishTime = publishTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
