package cn.poetize.blog.service.dto;

public record LoginResponse(
        String token,
        long expiresIn
) { }
