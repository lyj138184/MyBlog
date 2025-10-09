package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 更新留言内容的请求体。
 */
public record UpdateGuestbookMessageRequest(
        @NotBlank(message = "昵称不能为空")
        String nickname,
        String email,
        String website,
        @NotBlank(message = "留言内容不能为空")
        String content,
        String bubbleColor
) {
}
