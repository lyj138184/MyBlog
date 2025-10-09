package cn.poetize.blog.service;

import cn.poetize.blog.ServiceTestSupport;
import cn.poetize.blog.service.dto.AlbumDTO;
import cn.poetize.blog.service.dto.AlbumSaveRequest;
import cn.poetize.blog.service.dto.PhotoDTO;
import cn.poetize.blog.service.dto.PhotoSaveRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link AlbumService} 的集成测试，覆盖相册与照片的核心行为。
 */
class AlbumServiceImplTest extends ServiceTestSupport {

    @Autowired
    private AlbumService albumService;

    @Test
    @DisplayName("相册列表应只返回已公开内容，并支持分类过滤")
    void listAlbums_shouldRespectVisibilityAndCategory() {
        AlbumDTO travelAlbum = albumService.createAlbum(new AlbumSaveRequest(
                "九寨沟的水",
                "日光下的层叠蓝绿",
                "https://cdn.example.com/albums/travel-cover.jpg",
                "旅行",
                1,
                Boolean.TRUE
        ));
        albumService.createPhoto(new PhotoSaveRequest(
                travelAlbum.id(),
                "https://cdn.example.com/albums/travel-1.jpg",
                "镜海晨雾",
                "薄雾轻拂湖面。",
                LocalDateTime.of(2020, 10, 1, 7, 30)
        ));

        albumService.createAlbum(new AlbumSaveRequest(
                "私密日记",
                "仅供自己回味的片段",
                "https://cdn.example.com/albums/private-cover.jpg",
                "生活",
                2,
                Boolean.FALSE
        ));

        List<AlbumDTO> publicAlbums = albumService.listAlbums(null, false);
        assertThat(publicAlbums).hasSize(1);
        assertThat(publicAlbums.get(0).photoCount()).isEqualTo(1);

        List<AlbumDTO> travelAlbums = albumService.listAlbums("旅行", true);
        assertThat(travelAlbums).hasSize(1);
        assertThat(travelAlbums.get(0).id()).isEqualTo(travelAlbum.id());
    }

    @Test
    @DisplayName("创建照片后应能在列表中按时间倒序读取，缺少相册时抛出异常")
    void listPhotos_shouldReturnChronologicallyAndValidateAlbum() {
        AlbumDTO album = albumService.createAlbum(new AlbumSaveRequest(
                "生活即诗",
                "记录日常里的闪光点",
                "https://cdn.example.com/albums/life-cover.jpg",
                "生活",
                3,
                Boolean.TRUE
        ));

        PhotoDTO first = albumService.createPhoto(new PhotoSaveRequest(
                album.id(),
                "https://cdn.example.com/albums/life-1.jpg",
                "清晨的阳光",
                "餐桌上的第一缕光。",
                LocalDateTime.of(2023, 3, 8, 8, 0)
        ));
        PhotoDTO second = albumService.createPhoto(new PhotoSaveRequest(
                album.id(),
                "https://cdn.example.com/albums/life-2.jpg",
                "傍晚的雨后",
                "湿漉漉的柏油路面映出天光。",
                LocalDateTime.of(2023, 3, 8, 18, 45)
        ));

        List<PhotoDTO> photos = albumService.listPhotos(album.id());
        assertThat(photos).hasSize(2);
        assertThat(photos.get(0).id()).isEqualTo(second.id());
        assertThat(photos.get(photos.size() - 1).id()).isEqualTo(first.id());

        assertThatThrownBy(() -> albumService.listPhotos(9999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Album not found");
    }
}
