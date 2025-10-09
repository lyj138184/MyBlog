package cn.poetize.blog.service.dto;

import cn.poetize.blog.domain.site.FriendLinkStatus;

import java.time.LocalDateTime;

/**
 * Detailed friend link info surfaced in the admin console.
 */
public record FriendLinkAdminDTO(
        Long id,
        String siteName,
        String siteUrl,
        String avatarUrl,
        String description,
        Integer priority,
        String category,
        boolean subscribe,
        FriendLinkStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) { }
