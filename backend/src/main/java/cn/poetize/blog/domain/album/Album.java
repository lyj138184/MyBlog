package cn.poetize.blog.domain.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 相册实体，对应 t_album 表，记录图片集合的信息。
 */
@Entity
@Table(name = "t_album")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 相册标题 */
    @Column(nullable = false)
    private String title;

    /** 相册简介 */
    private String description;

    /** 封面图片地址 */
    @Column(name = "cover_image")
    private String coverImage;

    /** 所属分类名称 */
    private String category;

    /** 展示排序值 */
    @Column(name = "display_order")
    private Integer displayOrder;

    /** 是否对外展示 */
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

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public String getCategory() {
        return category;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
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

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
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
