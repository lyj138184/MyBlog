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
 * 友链后台管理控制器。
 */
@RestController
@RequestMapping("/api/admin/friend-links")
public class AdminFriendLinkController {

    private final FriendLinkAdminService friendLinkAdminService;

    public AdminFriendLinkController(FriendLinkAdminService friendLinkAdminService) {
        this.friendLinkAdminService = friendLinkAdminService;
    }

    /** 分页查询友链 */
    @GetMapping
    public ApiResponse<PageResponse<FriendLinkAdminDTO>> listFriendLinks(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(friendLinkAdminService.listFriendLinks(status, page, size));
    }

    /** 新建友链 */
    @PostMapping
    public ApiResponse<FriendLinkAdminDTO> createFriendLink(@Valid @RequestBody FriendLinkSaveRequest request) {
        return ApiResponse.success(friendLinkAdminService.createFriendLink(request));
    }

    /** 更新友链 */
    @PutMapping("/{id}")
    public ApiResponse<FriendLinkAdminDTO> updateFriendLink(@PathVariable Long id,
                                                            @Valid @RequestBody FriendLinkSaveRequest request) {
        return ApiResponse.success(friendLinkAdminService.updateFriendLink(id, request));
    }

    /** 修改状态 */
    @PostMapping("/{id}/status")
    public ApiResponse<FriendLinkAdminDTO> updateFriendLinkStatus(@PathVariable Long id,
                                                                  @Valid @RequestBody FriendLinkStatusUpdateRequest request) {
        return ApiResponse.success(friendLinkAdminService.updateFriendLinkStatus(id, request));
    }

    /** 删除友链 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFriendLink(@PathVariable Long id) {
        friendLinkAdminService.deleteFriendLink(id);
        return ApiResponse.success();
    }
}
