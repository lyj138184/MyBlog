package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.HomeService;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}

