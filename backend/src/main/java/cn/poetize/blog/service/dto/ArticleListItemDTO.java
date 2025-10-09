package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleListItemDTO(
        Long id,
        String title,
        String summary,
        String coverImage,
        Long views,
        Long likes,
        LocalDateTime publishTime,
        AuthorDTO author,
        CategoryDTO category,
        List<TagDTO> tags
) { }
