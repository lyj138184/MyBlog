package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

/**
 * 照片展示 DTO。
 */
public record PhotoDTO(
        Long id,
        Long albumId,
        String url,
        String title,
        String description,
        LocalDateTime takenAt,
        LocalDateTime createTime
) {
}
