package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

/**
 * 媒体资源展示 DTO。
 */
public record MediaResourceDTO(
        Long id,
        String originalName,
        String storedName,
        String url,
        String storagePlatform,
        String contentType,
        Long sizeBytes,
        LocalDateTime createTime
) {
}
