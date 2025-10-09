package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;

public record CommentAdminDTO(
        Long id,
        Long articleId,
        String articleTitle,
        Long userId,
        String userNickname,
        Long parentId,
        String status,
        String content,
        LocalDateTime createTime
) { }
