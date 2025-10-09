package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.AlbumDTO;
import cn.poetize.blog.service.dto.AlbumSaveRequest;
import cn.poetize.blog.service.dto.PhotoDTO;
import cn.poetize.blog.service.dto.PhotoSaveRequest;

import java.util.List;

/**
 * 相册业务接口，负责维护相册与照片资源。
 */
public interface AlbumService {

    /** 查询相册列表 */
    List<AlbumDTO> listAlbums(String category, boolean includeHidden);

    /** 获取相册详情 */
    AlbumDTO getAlbum(Long id);

    /** 创建相册 */
    AlbumDTO createAlbum(AlbumSaveRequest request);

    /** 更新相册 */
    AlbumDTO updateAlbum(Long id, AlbumSaveRequest request);

    /** 删除相册 */
    void deleteAlbum(Long id);

    /** 查询相册中的照片 */
    List<PhotoDTO> listPhotos(Long albumId);

    /** 添加照片 */
    PhotoDTO createPhoto(PhotoSaveRequest request);

    /** 更新照片 */
    PhotoDTO updatePhoto(Long id, PhotoSaveRequest request);

    /** 删除照片 */
    void deletePhoto(Long id);
}
