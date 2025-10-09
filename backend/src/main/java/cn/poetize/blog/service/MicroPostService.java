package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.CreateMicroPostRequest;
import cn.poetize.blog.service.dto.MicroPostDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateMicroPostRequest;

/**
 * 随笔业务接口，负责处理微型动态的增删改查。
 */
public interface MicroPostService {

    /**
     * 分页查询随笔列表。
     *
     * @param page 页码
     * @param size 每页数量
     * @param includeHidden 是否包含隐藏内容
     */
    PageResponse<MicroPostDTO> listMicroPosts(int page, int size, boolean includeHidden);

    /** 按 ID 获取随笔详情 */
    MicroPostDTO getMicroPost(Long id);

    /** 创建随笔 */
    MicroPostDTO createMicroPost(Long userId, CreateMicroPostRequest request);

    /** 更新随笔 */
    MicroPostDTO updateMicroPost(Long id, UpdateMicroPostRequest request);

    /** 删除随笔 */
    void deleteMicroPost(Long id);

    /** 更新可见性状态 */
    void toggleVisibility(Long id, boolean visible);

    /** 点赞随笔并返回最新数据 */
    MicroPostDTO incrementLike(Long id);

    /** 分享随笔并返回最新数据 */
    MicroPostDTO incrementShare(Long id);
}
