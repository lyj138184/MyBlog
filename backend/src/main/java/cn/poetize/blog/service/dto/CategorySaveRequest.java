package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategorySaveRequest(
        @NotBlank(message = "分类名称不能为空")
        @Size(max = 128, message = "分类名称长度不能超过128字符")
        String name,
        @Size(max = 255, message = "描述长度不能超过255字符")
        String description
) { }
