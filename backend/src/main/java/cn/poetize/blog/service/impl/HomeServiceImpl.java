package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.Article;
import cn.poetize.blog.domain.article.ArticleStatus;
import cn.poetize.blog.domain.article.Category;
import cn.poetize.blog.repository.ArticleRepository;
import cn.poetize.blog.repository.CategoryRepository;
import cn.poetize.blog.service.HomeService;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.HomeCategoryGroupDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 首页业务实现，聚合置顶文章与分类分组数据。
 */
@Service
public class HomeServiceImpl implements HomeService {

    private static final String ARTICLE_VIEW_CACHE_KEY_PREFIX = "article:view:";

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final StringRedisTemplate stringRedisTemplate;

    HomeServiceImpl(ArticleRepository articleRepository,
                    CategoryRepository categoryRepository,
                    @Nullable StringRedisTemplate stringRedisTemplate) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * {@inheritDoc}
     */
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

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<HomeCategoryGroupDTO> getGroupedArticles(int articlesPerCategory) {
        int size = Math.min(Math.max(articlesPerCategory, 1), 8);
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "createTime").and(Sort.by(Sort.Direction.ASC, "id")));
        if (categories.isEmpty()) {
            return List.of();
        }
        return categories.stream()
                .map(category -> toGroup(category, size))
                .filter(group -> !group.articles().isEmpty())
                .toList();
    }

    private HomeCategoryGroupDTO toGroup(Category category, int size) {
        List<ArticleSummaryDTO> articles = articleRepository
                .findByStatusAndCategoryId(ArticleStatus.PUBLISHED, category.getId(), PageRequest.of(0, size))
                .getContent()
                .stream()
                .map(this::toSummary)
                .toList();
        return new HomeCategoryGroupDTO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                articles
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
