package cn.poetize.blog.service.dto;

import java.util.List;

/**
 * 首页分类聚合数据 DTO。
 */
public record HomeCategoryGroupDTO(
        Long categoryId,
        String categoryName,
        String description,
        List<ArticleSummaryDTO> articles
) {
}
