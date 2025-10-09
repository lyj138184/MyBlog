package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 保存相册的请求参数。
 */
public record AlbumSaveRequest(
        @NotBlank(message = "标题不能为空")
        String title,
        String description,
        String coverImage,
        String category,
        Integer displayOrder,
        Boolean visible
) {
}
