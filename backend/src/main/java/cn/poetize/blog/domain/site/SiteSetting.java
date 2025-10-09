package cn.poetize.blog.domain.site;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Persisted blog wide configuration pulled into the meta endpoints.
 */
/**
 * 站点配置实体，对应 site_settings 表。
 */
@Entity
@Table(name = "site_settings")
public class SiteSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 站点名称 */
    @Column(name = "web_name", nullable = false)
    private String webName;

    /** 站点标题 */
    @Column(name = "web_title", nullable = false)
    private String webTitle;

    /** 站点标语 */
    private String slogan;

    /** 站点描述 */
    private String description;

    /** Logo 地址 */
    @Column(name = "logo_url")
    private String logoUrl;

    /** 头像地址 */
    @Column(name = "avatar_url")
    private String avatarUrl;

    /** 背景图 */
    @Column(name = "background_image")
    private String backgroundImage;

    /**
     * JSON array column persisted as raw string for flexible parsing.
     */
    private String notices;

    /**
     * JSON array column persisted as raw string for flexible parsing.
     */
    @Column(name = "random_cover")
    private String randomCover;

    /**
     * JSON object with optional extension properties.
     */
    private String ext;

    /**
     * JSON array describing available storage providers.
     */
    @Column(name = "store_types")
    private String storeTypes;

    /** 是否启用订阅 */
    @Column(name = "enable_subscribe")
    private boolean enableSubscribe;

    /** 创建时间 */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public String getWebName() {
        return webName;
    }

    public String getWebTitle() {
        return webTitle;
    }

    public String getSlogan() {
        return slogan;
    }

    public String getDescription() {
        return description;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public String getNotices() {
        return notices;
    }

    public String getRandomCover() {
        return randomCover;
    }

    public String getExt() {
        return ext;
    }

    public String getStoreTypes() {
        return storeTypes;
    }

    public boolean isEnableSubscribe() {
        return enableSubscribe;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setWebName(String webName) {
        this.webName = webName;
    }

    public void setWebTitle(String webTitle) {
        this.webTitle = webTitle;
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public void setNotices(String notices) {
        this.notices = notices;
    }

    public void setRandomCover(String randomCover) {
        this.randomCover = randomCover;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public void setStoreTypes(String storeTypes) {
        this.storeTypes = storeTypes;
    }

    public void setEnableSubscribe(boolean enableSubscribe) {
        this.enableSubscribe = enableSubscribe;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
