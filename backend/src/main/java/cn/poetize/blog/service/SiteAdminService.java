package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteInfoUpdateRequest;

/**
 * 站点配置后台接口。
 */
public interface SiteAdminService {

    /** 获取后台站点配置 */
    SiteInfoDTO getSiteInfoForAdmin();

    /** 更新站点配置 */
    SiteInfoDTO updateSiteInfo(SiteInfoUpdateRequest request);
}
