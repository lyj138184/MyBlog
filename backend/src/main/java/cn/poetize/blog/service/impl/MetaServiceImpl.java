package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.ArticleStatus;
import cn.poetize.blog.domain.comment.CommentStatus;
import cn.poetize.blog.domain.site.FriendLink;
import cn.poetize.blog.domain.site.FriendLinkStatus;
import cn.poetize.blog.domain.site.SiteSetting;
import cn.poetize.blog.domain.site.SiteStatisticsDaily;
import cn.poetize.blog.repository.ArticleRepository;
import cn.poetize.blog.repository.CategoryRepository;
import cn.poetize.blog.repository.CommentRepository;
import cn.poetize.blog.repository.FriendLinkRepository;
import cn.poetize.blog.repository.SiteSettingRepository;
import cn.poetize.blog.repository.SiteStatisticsDailyRepository;
import cn.poetize.blog.repository.TagRepository;
import cn.poetize.blog.service.MetaService;
import cn.poetize.blog.service.dto.FriendLinkDTO;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteSummaryDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Provides site wide metadata consumed by the public pages.
 */
@Service
public class MetaServiceImpl implements MetaService {

    private static final Logger log = LoggerFactory.getLogger(MetaServiceImpl.class);

    private final SiteSettingRepository siteSettingRepository;
    private final SiteStatisticsDailyRepository statisticsDailyRepository;
    private final FriendLinkRepository friendLinkRepository;
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;
    private final ObjectMapper objectMapper;

    public MetaServiceImpl(SiteSettingRepository siteSettingRepository,
                           SiteStatisticsDailyRepository statisticsDailyRepository,
                           FriendLinkRepository friendLinkRepository,
                           ArticleRepository articleRepository,
                           CategoryRepository categoryRepository,
                           TagRepository tagRepository,
                           CommentRepository commentRepository,
                           ObjectMapper objectMapper) {
        this.siteSettingRepository = siteSettingRepository;
        this.statisticsDailyRepository = statisticsDailyRepository;
        this.friendLinkRepository = friendLinkRepository;
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.commentRepository = commentRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public SiteInfoDTO getSiteInfo() {
        SiteSetting setting = siteSettingRepository.findTopByOrderByUpdatedAtDesc()
                .orElseThrow(() -> new IllegalStateException("Site setting must be initialized"));
        return new SiteInfoDTO(
                setting.getWebName(),
                setting.getWebTitle(),
                setting.getSlogan(),
                setting.getDescription(),
                setting.getLogoUrl(),
                setting.getAvatarUrl(),
                setting.getBackgroundImage(),
                readStringArray(setting.getNotices()),
                readStringArray(setting.getRandomCover()),
                readJson(setting.getExt()),
                readJson(setting.getStoreTypes()),
                setting.isEnableSubscribe()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public SiteSummaryDTO getSiteSummary() {
        long articleCount = articleRepository.countByStatus(ArticleStatus.PUBLISHED);
        long views = articleRepository.sumViewsByStatus(ArticleStatus.PUBLISHED);
        long categories = categoryRepository.count();
        long tags = tagRepository.count();
        long comments = commentRepository.countByStatus(CommentStatus.APPROVED);
        Optional<SiteStatisticsDaily> latestStat = statisticsDailyRepository.findTopByOrderByStatDateDesc();
        long pv = latestStat.map(SiteStatisticsDaily::getPv).orElse(0L);
        long uv = latestStat.map(SiteStatisticsDaily::getUv).orElse(0L);
        return new SiteSummaryDTO(
                articleCount,
                views,
                categories,
                tags,
                comments,
                pv,
                uv
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<FriendLinkDTO> getApprovedFriendLinks(@Nullable String category) {
        List<FriendLink> links;
        if (category == null || category.isBlank()) {
            links = friendLinkRepository.findByStatusOrderByPriorityAscCreatedAtDesc(FriendLinkStatus.APPROVED);
        } else {
            links = friendLinkRepository.findByStatusAndCategoryOrderByPriorityAscCreatedAtDesc(
                    FriendLinkStatus.APPROVED,
                    category
            );
        }
        if (links.isEmpty()) {
            return Collections.emptyList();
        }
        return links.stream()
                .map(link -> new FriendLinkDTO(
                        link.getId(),
                        link.getSiteName(),
                        link.getSiteUrl(),
                        link.getAvatarUrl(),
                        link.getDescription(),
                        link.getPriority(),
                        link.getCategory(),
                        link.isSubscribe()
                ))
                .toList();
    }

    private List<String> readStringArray(@Nullable String payload) {
        if (payload == null || payload.isBlank()) {
            return Collections.emptyList();
        }
        try {
            JsonNode node = objectMapper.readTree(payload);
            if (!node.isArray()) {
                return Collections.emptyList();
            }
            return objectMapper.convertValue(node, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException ex) {
            log.warn("Failed to parse array payload: {}", payload, ex);
            return Collections.emptyList();
        }
    }

    private JsonNode readJson(@Nullable String payload) {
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
