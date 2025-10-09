package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.MediaResourceDTO;
import cn.poetize.blog.service.dto.PageResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 媒体资源业务接口，负责文件上传与管理。
 */
public interface MediaResourceService {

    /** 上传文件并返回资源信息 */
    MediaResourceDTO upload(MultipartFile file, Long userId);

    /** 分页查询资源列表 */
    PageResponse<MediaResourceDTO> list(int page, int size, String platform, String keyword);

    /** 删除指定资源 */
    void delete(Long id);
}
