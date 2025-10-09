package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.GuestbookService;
import cn.poetize.blog.service.dto.GuestbookMessageDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.UpdateGuestbookStatusRequest;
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
 * 留言墙后台管理接口。
 */
@RestController
@RequestMapping("/api/admin/guestbook")
public class AdminGuestbookController {

    private final GuestbookService guestbookService;

    public AdminGuestbookController(GuestbookService guestbookService) {
        this.guestbookService = guestbookService;
    }

    /** 查询后台留言列表 */
    @GetMapping("/messages")
    public ApiResponse<PageResponse<GuestbookMessageDTO>> listMessages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(defaultValue = "ALL") String status
    ) {
        return ApiResponse.success(guestbookService.listMessages(page, size, status));
    }

    /** 更新留言内容 */
    @PutMapping("/messages/{id}")
    public ApiResponse<GuestbookMessageDTO> updateMessage(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateGuestbookMessageRequest request) {
        return ApiResponse.success(guestbookService.updateMessage(id, request));
    }

    /** 修改留言状态 */
    @PostMapping("/messages/{id}/status")
    public ApiResponse<GuestbookMessageDTO> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateGuestbookStatusRequest request) {
        return ApiResponse.success(guestbookService.updateStatus(id, request));
    }

    /** 删除留言 */
    @DeleteMapping("/messages/{id}")
    public ApiResponse<Void> deleteMessage(@PathVariable Long id) {
        guestbookService.deleteMessage(id);
        return ApiResponse.success();
    }
}
