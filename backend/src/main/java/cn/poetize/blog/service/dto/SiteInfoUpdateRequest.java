package cn.poetize.blog.service.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Map;

/**
 * Payload used by administrators to update global site settings.
 */
public record SiteInfoUpdateRequest(
        @NotBlank(message = "站点名称不能为空")
        String webName,
        @NotBlank(message = "站点标题不能为空")
        String webTitle,
        String slogan,
        String description,
        String logoUrl,
        String avatarUrl,
        String backgroundImage,
        List<String> notices,
        List<String> randomCovers,
        Map<String, Object> ext,
        Map<String, Object> storeTypes,
        Boolean enableSubscribe
) { }
