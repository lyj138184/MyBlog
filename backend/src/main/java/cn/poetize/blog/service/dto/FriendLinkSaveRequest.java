package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Payload for creating or updating a friend link.
 */
public record FriendLinkSaveRequest(
        @NotBlank(message = "站点名称不能为空")
        String siteName,
        @NotBlank(message = "站点链接不能为空")
        @Pattern(regexp = "https?://.+", message = "站点链接必须是有效的 http 或 https 地址")
        String siteUrl,
        String avatarUrl,
        String description,
        Integer priority,
        @NotBlank(message = "分类不能为空")
        String category,
        Boolean subscribe
) { }
