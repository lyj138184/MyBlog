package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

public record ArticleSummaryDTO(
        Long id,
        String title,
        String summary,
        String coverImage,
        Long views,
        Long likes,
        LocalDateTime publishTime
) { }

