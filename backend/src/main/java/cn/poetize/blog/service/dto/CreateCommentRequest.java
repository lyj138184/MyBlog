package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        Long parentId,
        @NotBlank(message = "评论内容不能为空")
        @Size(max = 2000, message = "评论内容长度不能超过2000字符")
        String content
) { }
