package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.SiteAdminService;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteInfoUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站点配置后台控制器。
 */
@RestController
@RequestMapping("/api/admin/meta/site")
public class AdminSiteController {

    private final SiteAdminService siteAdminService;

    public AdminSiteController(SiteAdminService siteAdminService) {
        this.siteAdminService = siteAdminService;
    }

    /** 查询站点配置 */
    @GetMapping
    public ApiResponse<SiteInfoDTO> getSiteInfo() {
        return ApiResponse.success(siteAdminService.getSiteInfoForAdmin());
    }

    /** 更新站点配置 */
    @PutMapping
    public ApiResponse<SiteInfoDTO> updateSiteInfo(@Valid @RequestBody SiteInfoUpdateRequest request) {
        return ApiResponse.success(siteAdminService.updateSiteInfo(request));
    }
}
