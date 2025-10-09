package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.Article;
import cn.poetize.blog.domain.article.ArticleStatus;
import cn.poetize.blog.repository.ArticleRepository;
import cn.poetize.blog.service.HomeService;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HomeServiceImpl implements HomeService {

    private static final String ARTICLE_VIEW_CACHE_KEY_PREFIX = "article:view:";

    private final ArticleRepository articleRepository;
    private final StringRedisTemplate stringRedisTemplate;

    HomeServiceImpl(ArticleRepository articleRepository, @Nullable StringRedisTemplate stringRedisTemplate) {
        this.articleRepository = articleRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleSummaryDTO> getTopArticles(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 20);
        List<Article> articles = articleRepository.findByStatusAndIsTopTrueOrderByPublishTimeDesc(
                ArticleStatus.PUBLISHED,
                PageRequest.of(0, safeLimit)
        );
        return articles.stream()
                .map(this::toSummary)
                .toList();
    }

    private ArticleSummaryDTO toSummary(Article article) {
        return new ArticleSummaryDTO(
                article.getId(),
                article.getTitle(),
                article.getSummary(),
                article.getCoverImage(),
                getCombinedViews(article.getId(), article.getViews()),
                article.getLikes() == null ? 0L : article.getLikes(),
                article.getPublishTime()
        );
    }

    private long getCombinedViews(Long articleId, Long storedViews) {
        long base = storedViews == null ? 0L : storedViews;
        if (stringRedisTemplate == null) {
            return base;
        }
        try {
            String cached = stringRedisTemplate.opsForValue().get(ARTICLE_VIEW_CACHE_KEY_PREFIX + articleId);
            if (cached == null || cached.isBlank()) {
                return base;
            }
            return base + Long.parseLong(cached);
        } catch (NumberFormatException ex) {
            return base;
        }
    }
}
