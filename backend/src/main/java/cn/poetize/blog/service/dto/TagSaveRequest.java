package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagSaveRequest(
        @NotBlank(message = "标签名称不能为空")
        @Size(max = 128, message = "标签名称长度不能超过128字符")
        String name
) { }
