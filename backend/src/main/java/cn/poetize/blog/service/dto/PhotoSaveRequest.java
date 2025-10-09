package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 保存照片的请求参数。
 */
public record PhotoSaveRequest(
        @NotNull(message = "相册ID不能为空")
        Long albumId,
        @NotBlank(message = "图片地址不能为空")
        String url,
        String title,
        String description,
        LocalDateTime takenAt
) {
}
