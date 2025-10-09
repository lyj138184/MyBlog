package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * 创建留言请求体。
 */
public record CreateGuestbookMessageRequest(
        @NotBlank(message = "昵称不能为空")
        String nickname,
        @Email(message = "邮箱格式不正确")
        String email,
        String website,
        @NotBlank(message = "留言内容不能为空")
        String content,
        String bubbleColor
) {
}
