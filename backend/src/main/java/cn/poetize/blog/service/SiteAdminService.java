package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteInfoUpdateRequest;

/**
 * Administrative operations for global site configuration.
 */
public interface SiteAdminService {

    SiteInfoDTO getSiteInfoForAdmin();

    SiteInfoDTO updateSiteInfo(SiteInfoUpdateRequest request);
}
