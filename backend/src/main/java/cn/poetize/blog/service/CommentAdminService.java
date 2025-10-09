package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CommentAdminDTO;
import cn.poetize.blog.service.dto.PageResponse;

/**
 * 评论后台管理接口。
 */
public interface CommentAdminService {

    /** 分页查询评论 */
    PageResponse<CommentAdminDTO> listComments(String status, int page, int size);

    /** 调整评论状态 */
    CommentAdminDTO updateCommentStatus(Long id, String status);

    /** 删除评论 */
    void deleteComment(Long id);
}
