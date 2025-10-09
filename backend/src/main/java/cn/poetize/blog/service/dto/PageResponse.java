package cn.poetize.blog.service.dto;

import java.util.List;

public record PageResponse<T>(
        long total,
        int page,
        int size,
        int totalPages,
        List<T> records
) { }
