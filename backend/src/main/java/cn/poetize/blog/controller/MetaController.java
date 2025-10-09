package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.MetaService;
import cn.poetize.blog.service.dto.FriendLinkDTO;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteSummaryDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 站点元数据接口，提供基本信息、统计与友链数据。
 */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    /** 获取站点基础信息 */
    @GetMapping("/site-info")
    public ApiResponse<SiteInfoDTO> getSiteInfo() {
        return ApiResponse.success(metaService.getSiteInfo());
    }

    /** 获取站点统计概览 */
    @GetMapping("/summary")
    public ApiResponse<SiteSummaryDTO> getSiteSummary() {
        return ApiResponse.success(metaService.getSiteSummary());
    }

    /** 获取已审核友链 */
    @GetMapping("/friend-links")
    public ApiResponse<List<FriendLinkDTO>> getFriendLinks(@RequestParam(value = "category", required = false) String category) {
        return ApiResponse.success(metaService.getApprovedFriendLinks(category));
    }
}
