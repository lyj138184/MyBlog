package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.CommentAdminService;
import cn.poetize.blog.service.dto.CommentAdminDTO;
import cn.poetize.blog.service.dto.PageResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/comments")
public class AdminCommentController {

    private final CommentAdminService commentAdminService;

    public AdminCommentController(CommentAdminService commentAdminService) {
        this.commentAdminService = commentAdminService;
    }

    @GetMapping
    public ApiResponse<PageResponse<CommentAdminDTO>> listComments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(commentAdminService.listComments(status, page, size));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<CommentAdminDTO> updateStatus(@PathVariable Long id,
                                                     @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }
        return ApiResponse.success(commentAdminService.updateCommentStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentAdminService.deleteComment(id);
        return ApiResponse.success();
    }
}
