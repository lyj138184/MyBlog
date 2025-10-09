package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CommentAdminDTO;
import cn.poetize.blog.service.dto.PageResponse;

public interface CommentAdminService {

    PageResponse<CommentAdminDTO> listComments(String status, int page, int size);

    CommentAdminDTO updateCommentStatus(Long id, String status);

    void deleteComment(Long id);
}
