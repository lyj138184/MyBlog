package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.HomeService;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.HomeCategoryGroupDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页数据接口，提供置顶与分组文章数据。
 */
@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/top-articles")
    public ApiResponse<List<ArticleSummaryDTO>> getTopArticles(
            @RequestParam(name = "limit", defaultValue = "5") int limit) {
        return ApiResponse.success(homeService.getTopArticles(limit));
    }

    /** 获取按分类聚合的文章列表 */
    @GetMapping("/grouped-articles")
    public ApiResponse<List<HomeCategoryGroupDTO>> getGroupedArticles(
            @RequestParam(name = "limit", defaultValue = "4") int limit) {
        return ApiResponse.success(homeService.getGroupedArticles(limit));
    }
}
