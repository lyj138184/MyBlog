package cn.poetize.blog.service.dto;

/**
 * Snapshot counters rendered across dashboard widgets.
 */
public record SiteSummaryDTO(
        long totalArticles,
        long totalViews,
        long totalCategories,
        long totalTags,
        long totalComments,
        long todayPv,
        long todayUv
) { }
