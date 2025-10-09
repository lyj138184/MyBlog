package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CreateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.GuestbookMessageDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.UpdateGuestbookStatusRequest;

/**
 * 留言墙业务接口，提供留言的增删查改能力。
 */
public interface GuestbookService {

    /**
     * 分页查询留言列表。
     *
     * @param page 页码
     * @param size 每页数量
     * @param status 状态过滤
     */
    PageResponse<GuestbookMessageDTO> listMessages(int page, int size, String status);

    /** 根据 ID 获取留言 */
    GuestbookMessageDTO getMessage(Long id);

    /** 创建留言 */
    GuestbookMessageDTO createMessage(Long userId, CreateGuestbookMessageRequest request, String ipAddress);

    /** 修改留言 */
    GuestbookMessageDTO updateMessage(Long id, UpdateGuestbookMessageRequest request);

    /** 更新留言状态 */
    GuestbookMessageDTO updateStatus(Long id, UpdateGuestbookStatusRequest request);

    /** 删除留言 */
    void deleteMessage(Long id);
}
