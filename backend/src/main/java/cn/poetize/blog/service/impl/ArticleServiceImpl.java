package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.Article;
import cn.poetize.blog.domain.article.ArticleStatus;
import cn.poetize.blog.domain.article.Category;
import cn.poetize.blog.domain.article.ArticleTag;
import cn.poetize.blog.domain.comment.Comment;
import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.ArticleRepository;
import cn.poetize.blog.repository.ArticleTagRepository;
import cn.poetize.blog.repository.ArticleTagRepository.ArticleTagProjection;
import cn.poetize.blog.repository.CategoryRepository;
import cn.poetize.blog.repository.CommentRepository;
import cn.poetize.blog.repository.UserRepository;
import cn.poetize.blog.service.ArticleService;
import cn.poetize.blog.service.dto.ArticleDetailDTO;
import cn.poetize.blog.service.dto.ArticleListItemDTO;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.ArchiveDTO;
import cn.poetize.blog.service.dto.ArticleAdminListItemDTO;
import cn.poetize.blog.service.dto.ArticleSaveRequest;
import cn.poetize.blog.service.dto.AuthorDTO;
import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.CommentDTO;
import cn.poetize.blog.service.dto.CreateCommentRequest;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.TagDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文章业务实现类，整合文章、评论、分类与标签等数据。
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    private static final Logger log = LoggerFactory.getLogger(ArticleServiceImpl.class);
    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_LIST_LIMIT = 20;
    private static final String ARTICLE_VIEW_CACHE_KEY_PREFIX = "article:view:";
    private static final long VIEW_FLUSH_THRESHOLD = 50L;
    private static final Duration VIEW_CACHE_TTL = Duration.ofHours(6);

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleTagRepository articleTagRepository;
    private final CommentRepository commentRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public ArticleServiceImpl(ArticleRepository articleRepository,
                              UserRepository userRepository,
                              CategoryRepository categoryRepository,
                              ArticleTagRepository articleTagRepository,
                              CommentRepository commentRepository,
                              @Nullable StringRedisTemplate stringRedisTemplate) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.articleTagRepository = articleTagRepository;
        this.commentRepository = commentRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArticleListItemDTO> getPublishedArticles(Long categoryId, Long tagId, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;

        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "publishTime"));
        Page<Article> articlePage;
        if (categoryId != null && tagId != null) {
            articlePage = articleRepository.findByStatusAndCategoryIdAndTagId(ArticleStatus.PUBLISHED, categoryId, tagId, pageRequest);
        } else if (categoryId != null) {
            articlePage = articleRepository.findByStatusAndCategoryId(ArticleStatus.PUBLISHED, categoryId, pageRequest);
        } else if (tagId != null) {
            articlePage = articleRepository.findByStatusAndTagId(ArticleStatus.PUBLISHED, tagId, pageRequest);
        } else {
            articlePage = articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageRequest);
        }

        return buildArticleListPage(articlePage, safePage, safeSize);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<ArticleSummaryDTO> getPopularArticles(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIST_LIMIT);
        PageRequest pageable = PageRequest.of(0, safeLimit,
                Sort.by(Sort.Direction.DESC, "views", "likes", "publishTime"));
        List<Article> articles = articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageable).getContent();
        return toSummaryList(articles);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<ArticleSummaryDTO> getLatestArticles(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIST_LIMIT);
        PageRequest pageable = PageRequest.of(0, safeLimit, Sort.by(Sort.Direction.DESC, "publishTime"));
        List<Article> articles = articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageable).getContent();
        return toSummaryList(articles);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public ArticleDetailDTO getArticleDetail(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));

        AuthorDTO author = null;
        if (article.getAuthorId() != null) {
            author = userRepository.findById(article.getAuthorId())
                    .map(this::buildAuthor)
                    .orElse(null);
        }

        CategoryDTO categoryDTO = null;
        if (article.getCategoryId() != null) {
            categoryDTO = categoryRepository.findById(article.getCategoryId())
                    .map(this::buildCategory)
                    .orElse(null);
        }

        List<TagDTO> tags = articleTagRepository.findTagsByArticleIds(List.of(article.getId())).stream()
                .map(row -> new TagDTO(row.getTagId(), row.getTagName()))
                .toList();

        return new ArticleDetailDTO(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getSummary(),
                article.getCoverImage(),
                getCombinedViews(article.getId(), article.getViews()),
                defaultZero(article.getLikes()),
                article.getPublishTime(),
                author,
                categoryDTO,
                tags
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<CommentDTO> getArticleComments(Long articleId) {
        articleRepository.findById(articleId)
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));

        List<Comment> comments = commentRepository.findByArticleIdOrderByCreateTimeAsc(articleId);
        if (comments.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, List<Comment>> childrenMap = comments.stream()
                .filter(comment -> comment.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId, LinkedHashMap::new, Collectors.toList()));

        List<Comment> roots = comments.stream()
                .filter(comment -> comment.getParentId() == null)
                .toList();

        Set<Long> userIds = comments.stream()
                .map(Comment::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return buildCommentTree(roots, childrenMap, userMap);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CommentDTO addComment(Long articleId, Long userId, CreateCommentRequest request) {
        Article article = articleRepository.findById(articleId)
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));

        if (Boolean.FALSE.equals(article.getAllowComment())) {
            throw new IllegalStateException("Comments are closed for this article");
        }

        String content = request.content().trim();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("Comment content cannot be empty");
        }
        Long parentId = request.parentId();
        if (parentId != null) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
            if (!Objects.equals(parent.getArticleId(), articleId)) {
                throw new IllegalArgumentException("Parent comment does not belong to this article");
            }
        }

        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentRepository.save(comment);

        User author = userRepository.findById(userId).orElse(null);
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreateTime(),
                buildAuthor(author),
                Collections.emptyList()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public CommentDTO replyToComment(Long articleId, Long parentCommentId, Long userId, CreateCommentRequest request) {
        Article article = articleRepository.findById(articleId)
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));

        if (Boolean.FALSE.equals(article.getAllowComment())) {
            throw new IllegalStateException("Comments are closed for this article");
        }

        Comment parent = commentRepository.findById(parentCommentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
        if (!Objects.equals(parent.getArticleId(), articleId)) {
            throw new IllegalArgumentException("Parent comment does not belong to this article");
        }

        String content = request.content().trim();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("Comment content cannot be empty");
        }

        Comment comment = new Comment();
        comment.setArticleId(articleId);
        comment.setUserId(userId);
        comment.setParentId(parentCommentId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentRepository.save(comment);

        User author = userRepository.findById(userId).orElse(null);
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreateTime(),
                buildAuthor(author),
                Collections.emptyList()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void increaseArticleView(Long articleId) {
        articleRepository.findById(articleId)
                .filter(a -> a.getStatus() == ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));

        if (stringRedisTemplate != null) {
            try {
                String key = buildViewCacheKey(articleId);
                Long counter = stringRedisTemplate.opsForValue().increment(key);
                if (counter != null && counter == 1L) {
                    stringRedisTemplate.expire(key, VIEW_CACHE_TTL);
                }
                if (counter != null && counter >= VIEW_FLUSH_THRESHOLD) {
                    String cached = stringRedisTemplate.opsForValue().getAndSet(key, "0");
                    stringRedisTemplate.expire(key, VIEW_CACHE_TTL);
                    long delta = parseLongSafely(cached);
                    if (delta > 0) {
                        articleRepository.incrementViews(articleId, delta);
                    }
                }
                return;
            } catch (Exception ex) {
                log.warn("Failed to update article view in Redis, fallback to DB. articleId={}", articleId, ex);
            }
        }
        articleRepository.incrementViews(articleId, 1L);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArticleAdminListItemDTO> getArticlesForAdmin(String status, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;
        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "updateTime"));

        Page<Article> articlePage;
        if (status != null && !status.isBlank()) {
            ArticleStatus articleStatus = parseStatus(status);
            articlePage = articleRepository.findByStatus(articleStatus, pageRequest);
        } else {
            articlePage = articleRepository.findAll(pageRequest);
        }

        if (articlePage.isEmpty()) {
            return new PageResponse<>(articlePage.getTotalElements(), safePage + 1, safeSize, articlePage.getTotalPages(), Collections.emptyList());
        }

        List<Article> articles = articlePage.getContent();
        Set<Long> categoryIds = articles.stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Category> categoryMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        List<Long> articleIds = articles.stream().map(Article::getId).toList();
        Map<Long, List<TagDTO>> tagsMap = articleIds.isEmpty() ? Collections.emptyMap() :
                articleTagRepository.findTagsByArticleIds(articleIds).stream()
                        .collect(Collectors.groupingBy(ArticleTagProjection::getArticleId,
                                Collectors.mapping(row -> new TagDTO(row.getTagId(), row.getTagName()), Collectors.toList())));

        List<ArticleAdminListItemDTO> records = new ArrayList<>(articles.size());
        for (Article article : articles) {
            CategoryDTO categoryDTO = buildCategory(categoryMap.get(article.getCategoryId()));
            List<TagDTO> tagDTOs = tagsMap.getOrDefault(article.getId(), Collections.emptyList());
            records.add(new ArticleAdminListItemDTO(
                    article.getId(),
                    article.getTitle(),
                    article.getStatus() != null ? article.getStatus().name() : null,
                    article.getIsTop(),
                    article.getAllowComment(),
                    article.getPublishTime(),
                    article.getCreateTime(),
                    getCombinedViews(article.getId(), article.getViews()),
                    defaultZero(article.getLikes()),
                    categoryDTO,
                    tagDTOs
            ));
        }

        return new PageResponse<>(
                articlePage.getTotalElements(),
                safePage + 1,
                safeSize,
                articlePage.getTotalPages(),
                records
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public ArticleDetailDTO getArticleDetailForAdmin(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));
        return buildArticleDetail(article);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ArticleDetailDTO createArticle(Long userId, ArticleSaveRequest request) {
        Article article = new Article();
        applyArticleFields(article, request, userId, true);
        Article saved = articleRepository.save(article);
        applyTags(saved.getId(), request.tagIds());
        return buildArticleDetail(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ArticleDetailDTO updateArticle(Long articleId, Long userId, ArticleSaveRequest request) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new IllegalArgumentException("Article not found"));
        applyArticleFields(article, request, userId, false);
        Article saved = articleRepository.save(article);
        applyTags(articleId, request.tagIds());
        return buildArticleDetail(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteArticle(Long articleId) {
        articleTagRepository.deleteByArticleId(articleId);
        articleRepository.deleteById(articleId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArticleListItemDTO> searchArticles(String keyword, int page, int size) {
        if (keyword == null || keyword.isBlank()) {
            int normalizedPage = Math.max(page, 1);
            int normalizedSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
            return new PageResponse<>(0L, normalizedPage, normalizedSize, 0, Collections.emptyList());
        }
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;
        PageRequest pageRequest = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "publishTime")
        );
        Page<Article> articlePage = articleRepository.searchByKeyword(
                ArticleStatus.PUBLISHED,
                keyword.trim(),
                pageRequest
        );
        return buildArticleListPage(articlePage, safePage, safeSize);
    }

    private List<ArticleSummaryDTO> toSummaryList(List<Article> articles) {
        if (articles == null || articles.isEmpty()) {
            return Collections.emptyList();
        }
        return articles.stream().map(this::toSummary).toList();
    }

    private ArticleSummaryDTO toSummary(Article article) {
        return new ArticleSummaryDTO(
                article.getId(),
                article.getTitle(),
                article.getSummary(),
                article.getCoverImage(),
                getCombinedViews(article.getId(), article.getViews()),
                defaultZero(article.getLikes()),
                article.getPublishTime()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArchiveDTO> getArticleArchives() {
        List<Article> articles = articleRepository.findByStatusOrderByPublishTimeDesc(ArticleStatus.PUBLISHED);
        if (articles.isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashMap<YearMonth, List<ArticleSummaryDTO>> grouped = new LinkedHashMap<>();
        for (Article article : articles) {
            if (article.getPublishTime() == null) {
                continue;
            }
            YearMonth key = YearMonth.from(article.getPublishTime());
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(toSummary(article));
        }
        return grouped.entrySet().stream()
                .map(entry -> new ArchiveDTO(entry.getKey().toString(), entry.getValue()))
                .toList();
    }

    private List<CommentDTO> buildCommentTree(List<Comment> nodes,
                                              Map<Long, List<Comment>> childrenMap,
                                              Map<Long, User> userMap) {
        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }
        return nodes.stream()
                .map(comment -> new CommentDTO(
                        comment.getId(),
                        comment.getContent(),
                        comment.getCreateTime(),
                        buildAuthor(userMap.get(comment.getUserId())),
                        buildCommentTree(childrenMap.get(comment.getId()), childrenMap, userMap)
                ))
                .toList();
    }

    private AuthorDTO buildAuthor(User user) {
        if (user == null) {
            return null;
        }
        return new AuthorDTO(user.getId(), user.getNickname(), user.getAvatar());
    }

    private CategoryDTO buildCategory(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryDTO(category.getId(), category.getName(), category.getDescription());
    }

    private ArticleDetailDTO buildArticleDetail(Article article) {
        AuthorDTO author = null;
        if (article.getAuthorId() != null) {
            author = userRepository.findById(article.getAuthorId())
                    .map(this::buildAuthor)
                    .orElse(null);
        }

        CategoryDTO categoryDTO = null;
        if (article.getCategoryId() != null) {
            categoryDTO = categoryRepository.findById(article.getCategoryId())
                    .map(this::buildCategory)
                    .orElse(null);
        }

        List<TagDTO> tags = articleTagRepository.findTagsByArticleIds(java.util.List.of(article.getId())).stream()
                .map(row -> new TagDTO(row.getTagId(), row.getTagName()))
                .toList();

        return new ArticleDetailDTO(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getSummary(),
                article.getCoverImage(),
                getCombinedViews(article.getId(), article.getViews()),
                defaultZero(article.getLikes()),
                article.getPublishTime(),
                author,
                categoryDTO,
                tags
        );
    }

    private void applyArticleFields(Article article, ArticleSaveRequest request, Long userId, boolean isNew) {
        article.setTitle(request.title());
        article.setContent(request.content());
        article.setSummary(request.summary());
        article.setCoverImage(request.coverImage());
        article.setCategoryId(request.categoryId());

        ArticleStatus newStatus = parseStatus(request.status());
        article.setStatus(newStatus);

        boolean allowComment = request.allowComment() == null ? true : request.allowComment();
        article.setAllowComment(allowComment);
        boolean isTop = request.isTop() == null ? false : request.isTop();
        article.setIsTop(isTop);
        article.setUpdateTime(LocalDateTime.now());

        if (isNew) {
            article.setAuthorId(userId);
            article.setViews(0L);
            article.setLikes(0L);
            article.setCreateTime(LocalDateTime.now());
        }

        if (newStatus == ArticleStatus.PUBLISHED) {
            if (article.getPublishTime() == null) {
                article.setPublishTime(LocalDateTime.now());
            }
        } else {
            article.setPublishTime(null);
        }
    }

    private void applyTags(Long articleId, List<Long> tagIds) {
        articleTagRepository.deleteByArticleId(articleId);
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        List<ArticleTag> relations = tagIds.stream()
                .map(tagId -> new ArticleTag(articleId, tagId))
                .toList();
        articleTagRepository.saveAll(relations);
    }

    private ArticleStatus parseStatus(String status) {
        try {
            return ArticleStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid article status: " + status);
        }
    }

    private long defaultZero(Long value) {
        return value == null ? 0L : value;
    }

    private long getCombinedViews(Long articleId, Long storedViews) {
        long base = defaultZero(storedViews);
        if (stringRedisTemplate == null) {
            return base;
        }
        try {
            String cached = stringRedisTemplate.opsForValue().get(buildViewCacheKey(articleId));
            if (cached == null || cached.isBlank()) {
                return base;
            }
            return base + Long.parseLong(cached);
        } catch (Exception ex) {
            log.debug("Failed to read cached views for articleId={}", articleId, ex);
            return base;
        }
    }

    private long parseLongSafely(String value) {
        if (value == null || value.isBlank()) {
            return 0L;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private String buildViewCacheKey(Long articleId) {
        return ARTICLE_VIEW_CACHE_KEY_PREFIX + articleId;
    }

    private PageResponse<ArticleListItemDTO> buildArticleListPage(Page<Article> articlePage,
                                                                  int safePage,
                                                                  int safeSize) {
        if (articlePage.isEmpty()) {
            return new PageResponse<>(
                    articlePage.getTotalElements(),
                    safePage + 1,
                    safeSize,
                    articlePage.getTotalPages(),
                    Collections.emptyList()
            );
        }

        List<Article> articles = articlePage.getContent();

        Set<Long> authorIds = articles.stream()
                .map(Article::getAuthorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> categoryIds = articles.stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, User> authorMap = userRepository.findAllById(authorIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        Map<Long, Category> categoryMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));

        List<Long> articleIds = articles.stream().map(Article::getId).toList();
        Map<Long, List<TagDTO>> tagsMap = articleIds.isEmpty()
                ? Collections.emptyMap()
                : articleTagRepository.findTagsByArticleIds(articleIds).stream()
                .collect(Collectors.groupingBy(ArticleTagProjection::getArticleId,
                        Collectors.mapping(row -> new TagDTO(row.getTagId(), row.getTagName()), Collectors.toList())));

        List<ArticleListItemDTO> records = new ArrayList<>(articles.size());
        for (Article article : articles) {
            AuthorDTO authorDTO = buildAuthor(authorMap.get(article.getAuthorId()));
            CategoryDTO categoryDTO = buildCategory(categoryMap.get(article.getCategoryId()));
            List<TagDTO> tagDTOs = tagsMap.getOrDefault(article.getId(), Collections.emptyList());

            records.add(new ArticleListItemDTO(
                    article.getId(),
                    article.getTitle(),
                    article.getSummary(),
                    article.getCoverImage(),
                    getCombinedViews(article.getId(), article.getViews()),
                    defaultZero(article.getLikes()),
                    article.getPublishTime(),
                    authorDTO,
                    categoryDTO,
                    tagDTOs
            ));
        }

        return new PageResponse<>(
                articlePage.getTotalElements(),
                safePage + 1,
                safeSize,
                articlePage.getTotalPages(),
                records
        );
    }
}
