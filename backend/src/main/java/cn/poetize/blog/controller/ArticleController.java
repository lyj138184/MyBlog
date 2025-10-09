package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.ArticleService;
import cn.poetize.blog.service.dto.ArticleListItemDTO;
import cn.poetize.blog.service.dto.ArticleDetailDTO;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.ArchiveDTO;
import cn.poetize.blog.service.dto.CommentDTO;
import cn.poetize.blog.service.dto.CreateCommentRequest;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 文章前台接口，提供文章列表、详情与评论能力。
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** 按条件分页查询文章 */
    @GetMapping
    public ApiResponse<PageResponse<ArticleListItemDTO>> listArticles(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(articleService.getPublishedArticles(categoryId, tagId, page, size));
    }

    /** 获取热门文章 */
    @GetMapping("/hot")
    public ApiResponse<List<ArticleSummaryDTO>> getHotArticles(
            @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.success(articleService.getPopularArticles(limit));
    }

    /** 获取最新文章 */
    @GetMapping("/latest")
    public ApiResponse<List<ArticleSummaryDTO>> getLatestArticles(
            @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.success(articleService.getLatestArticles(limit));
    }

    /** 关键字搜索 */
    @GetMapping("/search")
    public ApiResponse<PageResponse<ArticleListItemDTO>> searchArticles(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(articleService.searchArticles(keyword, page, size));
    }

    /** 查询归档 */
    @GetMapping("/archives")
    public ApiResponse<List<ArchiveDTO>> getArchives() {
        return ApiResponse.success(articleService.getArticleArchives());
    }

    /** 增加阅读量 */
    @PostMapping("/{id}/view")
    public ApiResponse<Void> increaseView(@PathVariable("id") Long id) {
        articleService.increaseArticleView(id);
        return ApiResponse.success();
    }

    /** 获取文章详情 */
    @GetMapping("/{id}")
    public ApiResponse<ArticleDetailDTO> getArticleDetail(@PathVariable("id") Long id) {
        return ApiResponse.success(articleService.getArticleDetail(id));
    }

    /** 获取文章评论 */
    @GetMapping("/{id}/comments")
    public ApiResponse<List<CommentDTO>> getArticleComments(@PathVariable("id") Long id) {
        return ApiResponse.success(articleService.getArticleComments(id));
    }

    /** 发表新评论 */
    @PostMapping("/{id}/comments")
    public ApiResponse<CommentDTO> createComment(@PathVariable("id") Long id,
                                                 @Valid @RequestBody CreateCommentRequest request,
                                                 Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(articleService.addComment(id, userId, request));
    }

    /** 回复评论 */
    @PostMapping("/{articleId}/comments/{commentId}/reply")
    public ApiResponse<CommentDTO> replyComment(@PathVariable("articleId") Long articleId,
                                                @PathVariable("commentId") Long commentId,
                                                @Valid @RequestBody CreateCommentRequest request,
                                                Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(articleService.replyToComment(articleId, commentId, userId, request));
    }

    private Long resolveUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Unauthorized");
        }
        Object principal = authentication.getPrincipal();
        String identifier;
        if (principal instanceof UserDetails userDetails) {
            identifier = userDetails.getUsername();
        } else {
            identifier = authentication.getName();
        }
        try {
            return Long.parseLong(identifier);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Invalid authenticated user");
        }
    }
}
