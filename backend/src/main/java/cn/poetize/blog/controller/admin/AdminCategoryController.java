package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.CategoryService;
import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.CategorySaveRequest;
import cn.poetize.blog.service.dto.TagDTO;
import cn.poetize.blog.service.dto.TagSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类标签后台管理控制器。
 */
@RestController
@RequestMapping("/api/admin/meta")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** 查询分类列表 */
    @GetMapping("/categories")
    public ApiResponse<List<CategoryDTO>> listCategories() {
        return ApiResponse.success(categoryService.getAllCategories());
    }

    /** 创建分类 */
    @PostMapping("/categories")
    public ApiResponse<CategoryDTO> createCategory(@Valid @RequestBody CategorySaveRequest request) {
        return ApiResponse.success(categoryService.createCategory(request));
    }

    /** 更新分类 */
    @PutMapping("/categories/{id}")
    public ApiResponse<CategoryDTO> updateCategory(@PathVariable Long id,
                                                   @Valid @RequestBody CategorySaveRequest request) {
        return ApiResponse.success(categoryService.updateCategory(id, request));
    }

    /** 删除分类 */
    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ApiResponse.success();
    }

    /** 查询标签列表 */
    @GetMapping("/tags")
    public ApiResponse<List<TagDTO>> listTags() {
        return ApiResponse.success(categoryService.getAllTags());
    }

    /** 创建标签 */
    @PostMapping("/tags")
    public ApiResponse<TagDTO> createTag(@Valid @RequestBody TagSaveRequest request) {
        return ApiResponse.success(categoryService.createTag(request));
    }

    /** 更新标签 */
    @PutMapping("/tags/{id}")
    public ApiResponse<TagDTO> updateTag(@PathVariable Long id,
                                         @Valid @RequestBody TagSaveRequest request) {
        return ApiResponse.success(categoryService.updateTag(id, request));
    }

    /** 删除标签 */
    @DeleteMapping("/tags/{id}")
    public ApiResponse<Void> deleteTag(@PathVariable Long id) {
        categoryService.deleteTag(id);
        return ApiResponse.success();
    }
}
