package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 随笔数据传输对象。
 */
public record MicroPostDTO(
        Long id,
        AuthorDTO author,
        String content,
        List<String> images,
        long likeCount,
        long commentCount,
        long shareCount,
        boolean pinned,
        boolean visible,
        LocalDateTime createTime
) {
}
