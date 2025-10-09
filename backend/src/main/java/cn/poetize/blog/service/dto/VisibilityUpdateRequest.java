package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 修改可见性状态的请求体。
 */
public record VisibilityUpdateRequest(
        @NotNull(message = "可见性不能为空")
        Boolean visible
) {
}
