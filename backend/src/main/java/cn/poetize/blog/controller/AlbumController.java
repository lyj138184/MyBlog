package cn.poetize.blog.controller;

import cn.poetize.blog.common.api.ApiResponse;
import cn.poetize.blog.service.AlbumService;
import cn.poetize.blog.service.dto.AlbumDTO;
import cn.poetize.blog.service.dto.PhotoDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台相册接口，提供相册与照片查询。
 */
@RestController
@RequestMapping("/api/albums")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /** 查询公开相册 */
    @GetMapping
    public ApiResponse<List<AlbumDTO>> listAlbums(@RequestParam(required = false) String category) {
        return ApiResponse.success(albumService.listAlbums(category, false));
    }

    /** 获取相册详情 */
    @GetMapping("/{id}")
    public ApiResponse<AlbumDTO> getAlbum(@PathVariable Long id) {
        return ApiResponse.success(albumService.getAlbum(id));
    }

    /** 查询相册照片 */
    @GetMapping("/{id}/photos")
    public ApiResponse<List<PhotoDTO>> listPhotos(@PathVariable Long id) {
        return ApiResponse.success(albumService.listPhotos(id));
    }
}
