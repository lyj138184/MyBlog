package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleAdminListItemDTO(
        Long id,
        String title,
        String status,
        Boolean isTop,
        Boolean allowComment,
        LocalDateTime publishTime,
        LocalDateTime createTime,
        Long views,
        Long likes,
        CategoryDTO category,
        List<TagDTO> tags
) { }
