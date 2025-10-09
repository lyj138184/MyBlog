package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.FriendLinkAdminService;
import cn.poetize.blog.service.dto.FriendLinkAdminDTO;
import cn.poetize.blog.service.dto.FriendLinkSaveRequest;
import cn.poetize.blog.service.dto.FriendLinkStatusUpdateRequest;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative endpoints for friend link moderation.
 */
@RestController
@RequestMapping("/api/admin/friend-links")
public class AdminFriendLinkController {

    private final FriendLinkAdminService friendLinkAdminService;

    public AdminFriendLinkController(FriendLinkAdminService friendLinkAdminService) {
        this.friendLinkAdminService = friendLinkAdminService;
    }

    @GetMapping
    public ApiResponse<PageResponse<FriendLinkAdminDTO>> listFriendLinks(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(friendLinkAdminService.listFriendLinks(status, page, size));
    }

    @PostMapping
    public ApiResponse<FriendLinkAdminDTO> createFriendLink(@Valid @RequestBody FriendLinkSaveRequest request) {
        return ApiResponse.success(friendLinkAdminService.createFriendLink(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<FriendLinkAdminDTO> updateFriendLink(@PathVariable Long id,
                                                            @Valid @RequestBody FriendLinkSaveRequest request) {
        return ApiResponse.success(friendLinkAdminService.updateFriendLink(id, request));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<FriendLinkAdminDTO> updateFriendLinkStatus(@PathVariable Long id,
                                                                  @Valid @RequestBody FriendLinkStatusUpdateRequest request) {
        return ApiResponse.success(friendLinkAdminService.updateFriendLinkStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFriendLink(@PathVariable Long id) {
        friendLinkAdminService.deleteFriendLink(id);
        return ApiResponse.success();
    }
}
