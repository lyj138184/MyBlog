package cn.poetize.blog.domain.album;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 相册照片实体，对应 t_photo 表，记录单张图片的元数据。
 */
@Entity
@Table(name = "t_photo")
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属相册 ID */
    @Column(name = "album_id", nullable = false)
    private Long albumId;

    /** 图片访问地址 */
    @Column(nullable = false)
    private String url;

    /** 图片标题 */
    private String title;

    /** 图片描述 */
    private String description;

    /** 拍摄时间 */
    @Column(name = "taken_at")
    private LocalDateTime takenAt;

    /** 上传时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    /** 最近更新时间 */
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public Long getAlbumId() {
        return albumId;
    }

    public String getUrl() {
        return url;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTakenAt() {
        return takenAt;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setAlbumId(Long albumId) {
        this.albumId = albumId;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTakenAt(LocalDateTime takenAt) {
        this.takenAt = takenAt;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
