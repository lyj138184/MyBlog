package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.MicroPostService;
import cn.poetize.blog.service.dto.CreateMicroPostRequest;
import cn.poetize.blog.service.dto.MicroPostDTO;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

/**
 * 随笔公开接口，提供列表与发布功能。
 */
@RestController
@RequestMapping("/api/micro-posts")
public class MicroPostController {

    private final MicroPostService microPostService;

    public MicroPostController(MicroPostService microPostService) {
        this.microPostService = microPostService;
    }

    /**
     * 分页查询公开随笔。
     */
    @GetMapping
    public ApiResponse<PageResponse<MicroPostDTO>> listMicroPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(microPostService.listMicroPosts(page, size, false));
    }

    /** 根据 ID 获取随笔详情 */
    @GetMapping("/{id}")
    public ApiResponse<MicroPostDTO> getMicroPost(@PathVariable Long id) {
        return ApiResponse.success(microPostService.getMicroPost(id));
    }

    /** 发布随笔 */
    @PostMapping
    public ApiResponse<MicroPostDTO> createMicroPost(@Valid @RequestBody CreateMicroPostRequest request,
                                                     Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(microPostService.createMicroPost(userId, request));
    }

    /** 点赞指定随笔 */
    @PostMapping("/{id}/like")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<MicroPostDTO> like(@PathVariable Long id) {
        return ApiResponse.success(microPostService.incrementLike(id));
    }

    /** 分享计数 */
    @PostMapping("/{id}/share")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<MicroPostDTO> share(@PathVariable Long id) {
        return ApiResponse.success(microPostService.incrementShare(id));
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
