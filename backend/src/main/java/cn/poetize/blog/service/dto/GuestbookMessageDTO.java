package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

/**
 * 留言墙展示 DTO。
 */
public record GuestbookMessageDTO(
        Long id,
        Long userId,
        String nickname,
        String email,
        String website,
        String content,
        String bubbleColor,
        String status,
        LocalDateTime createTime
) {
}
