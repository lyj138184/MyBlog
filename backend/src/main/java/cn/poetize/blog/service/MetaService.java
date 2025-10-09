package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.FriendLinkDTO;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteSummaryDTO;

import java.util.List;

/**
 * Aggregates blog level metadata for anonymous and admin views.
 */
public interface MetaService {

    SiteInfoDTO getSiteInfo();

    SiteSummaryDTO getSiteSummary();

    List<FriendLinkDTO> getApprovedFriendLinks(String category);
}
