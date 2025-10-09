package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.FriendLinkDTO;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteSummaryDTO;

import java.util.List;

/**
 * 元数据查询接口，提供站点信息、统计与友链。
 */
public interface MetaService {

    /** 获取站点公开信息 */
    SiteInfoDTO getSiteInfo();

    /** 获取站点统计 */
    SiteSummaryDTO getSiteSummary();

    /** 获取已审核友链 */
    List<FriendLinkDTO> getApprovedFriendLinks(String category);
}
