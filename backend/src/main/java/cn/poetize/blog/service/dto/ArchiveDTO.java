package cn.poetize.blog.service.dto;

import java.util.List;

public record ArchiveDTO(
        String month,
        List<ArticleSummaryDTO> articles
) { }
