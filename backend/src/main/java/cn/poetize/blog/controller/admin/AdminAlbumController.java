package cn.poetize.blog.controller.admin;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.AlbumService;
import cn.poetize.blog.service.dto.AlbumDTO;
import cn.poetize.blog.service.dto.AlbumSaveRequest;
import cn.poetize.blog.service.dto.PhotoDTO;
import cn.poetize.blog.service.dto.PhotoSaveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 相册后台管理接口。
 */
@RestController
@RequestMapping("/api/admin/albums")
public class AdminAlbumController {

    private final AlbumService albumService;

    public AdminAlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /** 查询管理端相册 */
    @GetMapping
    public ApiResponse<List<AlbumDTO>> listAlbums(@RequestParam(required = false) String category) {
        return ApiResponse.success(albumService.listAlbums(category, true));
    }

    /** 获取相册详情 */
    @GetMapping("/{id}")
    public ApiResponse<AlbumDTO> getAlbum(@PathVariable Long id) {
        return ApiResponse.success(albumService.getAlbum(id));
    }

    /** 新建相册 */
    @PostMapping
    public ApiResponse<AlbumDTO> createAlbum(@Valid @RequestBody AlbumSaveRequest request) {
        return ApiResponse.success(albumService.createAlbum(request));
    }

    /** 更新相册 */
    @PutMapping("/{id}")
    public ApiResponse<AlbumDTO> updateAlbum(@PathVariable Long id,
                                             @Valid @RequestBody AlbumSaveRequest request) {
        return ApiResponse.success(albumService.updateAlbum(id, request));
    }

    /** 删除相册 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAlbum(@PathVariable Long id) {
        albumService.deleteAlbum(id);
        return ApiResponse.success();
    }

    /** 查询相册下的照片 */
    @GetMapping("/{id}/photos")
    public ApiResponse<List<PhotoDTO>> listPhotos(@PathVariable Long id) {
        return ApiResponse.success(albumService.listPhotos(id));
    }

    /** 新增照片 */
    @PostMapping("/{id}/photos")
    public ApiResponse<PhotoDTO> createPhoto(@PathVariable Long id,
                                             @Valid @RequestBody PhotoSaveRequest request) {
        PhotoSaveRequest payload = new PhotoSaveRequest(
                id,
                request.url(),
                request.title(),
                request.description(),
                request.takenAt()
        );
        return ApiResponse.success(albumService.createPhoto(payload));
    }

    /** 更新照片 */
    @PutMapping("/photos/{photoId}")
    public ApiResponse<PhotoDTO> updatePhoto(@PathVariable("photoId") Long photoId,
                                             @Valid @RequestBody PhotoSaveRequest request) {
        return ApiResponse.success(albumService.updatePhoto(photoId, request));
    }

    /** 删除照片 */
    @DeleteMapping("/photos/{photoId}")
    public ApiResponse<Void> deletePhoto(@PathVariable("photoId") Long photoId) {
        albumService.deletePhoto(photoId);
        return ApiResponse.success();
    }
}
