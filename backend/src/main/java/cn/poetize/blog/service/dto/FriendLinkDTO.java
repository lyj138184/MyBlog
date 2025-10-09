package cn.poetize.blog.service.dto;

/**
 * Friend link info surfaced in the sidebar cards.
 */
public record FriendLinkDTO(
        Long id,
        String siteName,
        String siteUrl,
        String avatarUrl,
        String description,
        Integer priority,
        String category,
        boolean subscribe
) { }
