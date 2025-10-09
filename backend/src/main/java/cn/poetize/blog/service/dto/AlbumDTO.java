package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

/**
 * 相册展示 DTO。
 */
public record AlbumDTO(
        Long id,
        String title,
        String description,
        String coverImage,
        String category,
        int displayOrder,
        boolean visible,
        long photoCount,
        LocalDateTime createTime
) {
}
