package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.CategoryService;
import cn.poetize.blog.service.dto.CategoryDTO;
import cn.poetize.blog.service.dto.TagDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meta")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryDTO>> getCategories() {
        return ApiResponse.success(categoryService.getAllCategories());
    }

    @GetMapping("/tags")
    public ApiResponse<List<TagDTO>> getTags() {
        return ApiResponse.success(categoryService.getAllTags());
    }
}
