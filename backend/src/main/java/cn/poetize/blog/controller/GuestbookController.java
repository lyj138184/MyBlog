package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.GuestbookService;
import cn.poetize.blog.service.dto.CreateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.GuestbookMessageDTO;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 留言墙前台接口。
 */
@RestController
@RequestMapping("/api/guestbook")
public class GuestbookController {

    private final GuestbookService guestbookService;

    public GuestbookController(GuestbookService guestbookService) {
        this.guestbookService = guestbookService;
    }

    /**
     * 分页获取公开留言列表。
     */
    @GetMapping("/messages")
    public ApiResponse<PageResponse<GuestbookMessageDTO>> listMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ApiResponse.success(guestbookService.listMessages(page, size, null));
    }

    /** 获取单条留言详情 */
    @GetMapping("/messages/{id}")
    public ApiResponse<GuestbookMessageDTO> getMessage(@PathVariable Long id) {
        return ApiResponse.success(guestbookService.getMessage(id));
    }

    /** 创建留言 */
    @PostMapping("/messages")
    public ApiResponse<GuestbookMessageDTO> createMessage(@Valid @RequestBody CreateGuestbookMessageRequest request,
                                                          Authentication authentication,
                                                          HttpServletRequest servletRequest) {
        Long userId = resolveUserId(authentication);
        String ipAddress = servletRequest.getRemoteAddr();
        return ApiResponse.success(guestbookService.createMessage(userId, request, ipAddress));
    }

    private Long resolveUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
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
            return null;
        }
    }
}
