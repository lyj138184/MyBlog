package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.ArticleService;
import cn.poetize.blog.service.dto.ArticleAdminListItemDTO;
import cn.poetize.blog.service.dto.ArticleDetailDTO;
import cn.poetize.blog.service.dto.ArticleSaveRequest;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public ApiResponse<PageResponse<ArticleAdminListItemDTO>> listArticles(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(articleService.getArticlesForAdmin(status, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleDetailDTO> getArticle(@PathVariable("id") Long id) {
        return ApiResponse.success(articleService.getArticleDetailForAdmin(id));
    }

    @PostMapping
    public ApiResponse<ArticleDetailDTO> createArticle(@Valid @RequestBody ArticleSaveRequest request,
                                                       Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(articleService.createArticle(userId, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ArticleDetailDTO> updateArticle(@PathVariable("id") Long id,
                                                       @Valid @RequestBody ArticleSaveRequest request,
                                                       Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(articleService.updateArticle(id, userId, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteArticle(@PathVariable("id") Long id) {
        articleService.deleteArticle(id);
        return ApiResponse.success();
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
