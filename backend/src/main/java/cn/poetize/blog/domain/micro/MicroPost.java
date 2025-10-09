package cn.poetize.blog.domain.micro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 随笔实体，对应 t_micro_post 表，用于存储用户的碎片化动态。
 */
@Entity
@Table(name = "t_micro_post")
public class MicroPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 发布者用户 ID */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 随笔正文内容 */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * JSON array of image URLs stored as raw string payload for flexibility.
     */
    /** 图片地址 JSON 字符串 */
    @Column(columnDefinition = "JSON")
    private String images;

    /** 点赞数量 */
    @Column(name = "like_count")
    private Long likeCount;

    /** 评论数量（冗余字段） */
    @Column(name = "comment_count")
    private Long commentCount;

    /** 分享数量 */
    @Column(name = "share_count")
    private Long shareCount;

    /** 是否置顶展示 */
    @Column(name = "is_pinned")
    private Boolean pinned;

    /** 是否对外可见 */
    @Column(name = "visible")
    private Boolean visible;

    /** 创建时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 最近更新时间 */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public String getImages() {
        return images;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public Long getShareCount() {
        return shareCount;
    }

    public Boolean getPinned() {
        return pinned;
    }

    public Boolean getVisible() {
        return visible;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    public void setShareCount(Long shareCount) {
        this.shareCount = shareCount;
    }

    public void setPinned(Boolean pinned) {
        this.pinned = pinned;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
