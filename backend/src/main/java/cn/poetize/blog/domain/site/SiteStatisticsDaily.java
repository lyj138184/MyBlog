package cn.poetize.blog.domain.site;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Daily site wide metrics snapshot stored for analytics.
 */
@Entity
@Table(name = "site_statistics_daily")
public class SiteStatisticsDaily {

    @Id
    @Column(name = "stat_date")
    private LocalDate statDate;

    private Long pv;

    private Long uv;

    @Column(name = "article_count")
    private Integer articleCount;

    @Column(name = "comment_count")
    private Integer commentCount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public LocalDate getStatDate() {
        return statDate;
    }

    public Long getPv() {
        return pv;
    }

    public Long getUv() {
        return uv;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
