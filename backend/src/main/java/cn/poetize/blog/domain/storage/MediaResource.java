package cn.poetize.blog.domain.storage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 媒体资源实体，记录文件上传后的存储信息。
 */
@Entity
@Table(name = "t_media_resource")
public class MediaResource {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 原始文件名 */
    @Column(name = "original_name")
    private String originalName;

    /** 存储文件名（由存储服务生成） */
    @Column(name = "stored_name")
    private String storedName;

    /** 文件访问 URL */
    private String url;

    /** 存储平台标识 */
    @Column(name = "storage_platform")
    private String storagePlatform;

    /** 文件 MIME 类型 */
    @Column(name = "content_type")
    private String contentType;

    /** 文件大小（字节） */
    @Column(name = "size_bytes")
    private Long sizeBytes;

    /** 上传人 ID */
    @Column(name = "created_by")
    private Long createdBy;

    /** 上传时间 */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getStoredName() {
        return storedName;
    }

    public String getUrl() {
        return url;
    }

    public String getStoragePlatform() {
        return storagePlatform;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public void setStoredName(String storedName) {
        this.storedName = storedName;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setStoragePlatform(String storagePlatform) {
        this.storagePlatform = storagePlatform;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void setSizeBytes(Long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
