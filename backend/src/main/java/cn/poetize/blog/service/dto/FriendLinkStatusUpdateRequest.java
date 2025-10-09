package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for updating the moderation status of a friend link.
 */
public record FriendLinkStatusUpdateRequest(
        @NotBlank(message = "状态不能为空")
        String status
) { }
