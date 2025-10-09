package cn.poetize.blog.domain.guestbook;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * 留言墙实体，对应 t_guestbook_message 表，保存访客留言信息。
 */
@Entity
@Table(name = "t_guestbook_message")
public class GuestbookMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的用户 ID，游客可为空 */
    @Column(name = "user_id")
    private Long userId;

    /** 昵称 */
    @Column(nullable = false)
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 个人网站 */
    private String website;

    /** 留言正文 */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /** 留言 IP 地址 */
    @Column(name = "ip_address")
    private String ipAddress;

    /** 留言状态 */
    private String status;

    /** 弹幕颜色 */
    @Column(name = "bubble_color")
    private String bubbleColor;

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

    public String getNickname() {
        return nickname;
    }

    public String getEmail() {
        return email;
    }

    public String getWebsite() {
        return website;
    }

    public String getContent() {
        return content;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getStatus() {
        return status;
    }

    public String getBubbleColor() {
        return bubbleColor;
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

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setBubbleColor(String bubbleColor) {
        this.bubbleColor = bubbleColor;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
