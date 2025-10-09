package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * 创建随笔请求体。
 */
public record CreateMicroPostRequest(
        @NotBlank(message = "内容不能为空")
        String content,
        List<String> images,
        Boolean pinned,
        Boolean visible
) {
}
