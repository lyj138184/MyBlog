package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.FriendLinkAdminDTO;
import cn.poetize.blog.service.dto.FriendLinkSaveRequest;
import cn.poetize.blog.service.dto.FriendLinkStatusUpdateRequest;
import cn.poetize.blog.service.dto.PageResponse;

/**
 * Administrative CRUD operations for friend links.
 */
/**
 * 友链后台管理接口。
 */
public interface FriendLinkAdminService {

    /** 分页查询友链 */
    PageResponse<FriendLinkAdminDTO> listFriendLinks(String status, int page, int size);

    /** 新建友链 */
    FriendLinkAdminDTO createFriendLink(FriendLinkSaveRequest request);

    /** 更新友链 */
    FriendLinkAdminDTO updateFriendLink(Long id, FriendLinkSaveRequest request);

    /** 修改友链状态 */
    FriendLinkAdminDTO updateFriendLinkStatus(Long id, FriendLinkStatusUpdateRequest request);

    /** 删除友链 */
    void deleteFriendLink(Long id);
}
