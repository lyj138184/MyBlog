package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ArticleSaveRequest(
        @NotBlank(message = "标题不能为空")
        @Size(max = 180, message = "标题长度不能超过180字符")
        String title,
        @NotBlank(message = "内容不能为空")
        String content,
        @Size(max = 2000, message = "摘要长度不能超过2000字符")
        String summary,
        String coverImage,
        Long categoryId,
        @NotNull(message = "状态不能为空")
        String status,
        Boolean allowComment,
        Boolean isTop,
        List<Long> tagIds
) { }
