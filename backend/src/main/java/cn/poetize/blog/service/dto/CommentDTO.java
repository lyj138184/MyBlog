package cn.poetize.blog.service.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CommentDTO(
        Long id,
        String content,
        LocalDateTime createTime,
        AuthorDTO author,
        List<CommentDTO> replies
) { }
