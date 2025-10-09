package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.MicroPostService;
import cn.poetize.blog.service.dto.MicroPostDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateMicroPostRequest;
import cn.poetize.blog.service.dto.VisibilityUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 随笔后台管理接口。
 */
@RestController
@RequestMapping("/api/admin/micro-posts")
public class AdminMicroPostController {

    private final MicroPostService microPostService;

    public AdminMicroPostController(MicroPostService microPostService) {
        this.microPostService = microPostService;
    }

    /**
     * 分页查询随笔，包含隐藏条目。
     */
    @GetMapping
    public ApiResponse<PageResponse<MicroPostDTO>> listMicroPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success(microPostService.listMicroPosts(page, size, true));
    }

    /** 查看随笔详情 */
    @GetMapping("/{id}")
    public ApiResponse<MicroPostDTO> getMicroPost(@PathVariable Long id) {
        return ApiResponse.success(microPostService.getMicroPost(id));
    }

    /** 更新随笔 */
    @PutMapping("/{id}")
    public ApiResponse<MicroPostDTO> updateMicroPost(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateMicroPostRequest request) {
        return ApiResponse.success(microPostService.updateMicroPost(id, request));
    }

    /** 修改可见性 */
    @PatchMapping("/{id}/visibility")
    public ApiResponse<Void> updateVisibility(@PathVariable Long id,
                                              @Valid @RequestBody VisibilityUpdateRequest request) {
        microPostService.toggleVisibility(id, request.visible());
        return ApiResponse.success();
    }

    /** 删除随笔 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteMicroPost(@PathVariable Long id) {
        microPostService.deleteMicroPost(id);
        return ApiResponse.success();
    }
}
