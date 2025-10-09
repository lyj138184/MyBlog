package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.site.SiteSetting;
import cn.poetize.blog.repository.SiteSettingRepository;
import cn.poetize.blog.service.SiteAdminService;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteInfoUpdateRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class SiteAdminServiceImpl implements SiteAdminService {

    private static final Logger log = LoggerFactory.getLogger(SiteAdminServiceImpl.class);

    private final SiteSettingRepository siteSettingRepository;
    private final ObjectMapper objectMapper;

    public SiteAdminServiceImpl(SiteSettingRepository siteSettingRepository, ObjectMapper objectMapper) {
        this.siteSettingRepository = siteSettingRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public SiteInfoDTO getSiteInfoForAdmin() {
        SiteSetting setting = siteSettingRepository.findTopByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new IllegalStateException("Site setting must be initialized"));
        return toSiteInfoDTO(setting);
    }

    @Override
    @Transactional
    public SiteInfoDTO updateSiteInfo(SiteInfoUpdateRequest request) {
        SiteSetting setting = siteSettingRepository.findTopByOrderByUpdatedAtDesc()
                .orElseGet(SiteSetting::new);
        if (setting.getCreatedAt() == null) {
            setting.setCreatedAt(LocalDateTime.now());
        }

        setting.setWebName(request.webName());
        setting.setWebTitle(request.webTitle());
        setting.setSlogan(request.slogan());
        setting.setDescription(request.description());
        setting.setLogoUrl(request.logoUrl());
        setting.setAvatarUrl(request.avatarUrl());
        setting.setBackgroundImage(request.backgroundImage());
        setting.setNotices(writeArray(request.notices()));
        setting.setRandomCover(writeArray(request.randomCovers()));
        setting.setExt(writeObject(request.ext()));
        setting.setStoreTypes(writeObject(request.storeTypes()));
        if (request.enableSubscribe() != null) {
            setting.setEnableSubscribe(request.enableSubscribe());
        }
        setting.setUpdatedAt(LocalDateTime.now());

        SiteSetting saved = siteSettingRepository.save(setting);
        return toSiteInfoDTO(saved);
    }

    private String writeArray(List<String> values) {
        List<String> safeValues = values == null ? Collections.emptyList() : values;
        try {
            return objectMapper.writeValueAsString(safeValues);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize array payload: {}", safeValues, ex);
            return "[]";
        }
    }

    private String writeObject(Object value) {
        if (value == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize json payload: {}", value, ex);
            return "{}";
        }
    }

    private SiteInfoDTO toSiteInfoDTO(SiteSetting setting) {
        return new SiteInfoDTO(
                setting.getWebName(),
                setting.getWebTitle(),
                setting.getSlogan(),
                setting.getDescription(),
                setting.getLogoUrl(),
                setting.getAvatarUrl(),
                setting.getBackgroundImage(),
                readArray(setting.getNotices()),
                readArray(setting.getRandomCover()),
                readObject(setting.getExt()),
                readObject(setting.getStoreTypes()),
                setting.isEnableSubscribe()
        );
    }

    private List<String> readArray(String payload) {
        if (payload == null || payload.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(payload, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse array payload: {}", payload, ex);
            return Collections.emptyList();
        }
    }

    private JsonNode readObject(String payload) {
        if (payload == null || payload.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(payload);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse json payload: {}", payload, ex);
            return objectMapper.createObjectNode();
        }
    }
}
