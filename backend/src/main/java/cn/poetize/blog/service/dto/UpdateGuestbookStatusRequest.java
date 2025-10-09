package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 更新留言状态的请求体。
 */
public record UpdateGuestbookStatusRequest(
        @NotBlank(message = "状态不能为空")
        String status
) {
}
