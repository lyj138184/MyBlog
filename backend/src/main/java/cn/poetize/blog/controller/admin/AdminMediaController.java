package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.MediaResourceService;
import cn.poetize.blog.service.dto.MediaResourceDTO;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 媒体资源后台控制器，为管理端提供文件上传与列表能力。
 */
@RestController
@RequestMapping("/api/admin/media")
public class AdminMediaController {

    private final MediaResourceService mediaResourceService;

    public AdminMediaController(MediaResourceService mediaResourceService) {
        this.mediaResourceService = mediaResourceService;
    }

    /** 上传文件至对象存储 */
    @PostMapping("/upload")
    public ApiResponse<MediaResourceDTO> upload(@RequestParam("file") MultipartFile file,
                                                Authentication authentication) {
        Long userId = resolveUserId(authentication);
        return ApiResponse.success(mediaResourceService.upload(file, userId));
    }

    /** 分页查询已上传资源 */
    @GetMapping
    public ApiResponse<PageResponse<MediaResourceDTO>> list(@RequestParam(defaultValue = "1") @Min(1) int page,
                                                            @RequestParam(defaultValue = "12") @Min(1) int size,
                                                            @RequestParam(required = false) String platform,
                                                            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(mediaResourceService.list(page, size, platform, keyword));
    }

    /** 删除指定资源 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        mediaResourceService.delete(id);
        return ApiResponse.success();
    }

    /**
     * 解析认证用户 ID。
     */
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
