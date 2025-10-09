package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.FriendLinkAdminDTO;
import cn.poetize.blog.service.dto.FriendLinkSaveRequest;
import cn.poetize.blog.service.dto.FriendLinkStatusUpdateRequest;
import cn.poetize.blog.service.dto.PageResponse;

/**
 * Administrative CRUD operations for friend links.
 */
public interface FriendLinkAdminService {

    PageResponse<FriendLinkAdminDTO> listFriendLinks(String status, int page, int size);

    FriendLinkAdminDTO createFriendLink(FriendLinkSaveRequest request);

    FriendLinkAdminDTO updateFriendLink(Long id, FriendLinkSaveRequest request);

    FriendLinkAdminDTO updateFriendLinkStatus(Long id, FriendLinkStatusUpdateRequest request);

    void deleteFriendLink(Long id);
}
