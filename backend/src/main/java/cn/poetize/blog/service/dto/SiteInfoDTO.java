package cn.poetize.blog.service.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

/**
 * Represents the public site configuration block displayed on most pages.
 */
public record SiteInfoDTO(
        String webName,
        String webTitle,
        String slogan,
        String description,
        String logoUrl,
        String avatarUrl,
        String backgroundImage,
        List<String> notices,
        List<String> randomCovers,
        JsonNode extra,
        JsonNode storeTypes,
        boolean enableSubscribe
) { }
