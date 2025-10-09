package cn.poetize.blog.service;

import cn.poetize.blog.ServiceTestSupport;
import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.MicroPostRepository;
import cn.poetize.blog.service.dto.CreateMicroPostRequest;
import cn.poetize.blog.service.dto.MicroPostDTO;
import cn.poetize.blog.service.dto.PageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link MicroPostService} 的集成测试，验证随笔功能的核心路径。
 */
class MicroPostServiceImplTest extends ServiceTestSupport {

    @Autowired
    private MicroPostService microPostService;

    @Autowired
    private MicroPostRepository microPostRepository;

    @Test
    @DisplayName("创建随笔应持久化内容和图片，并返回携带作者信息的 DTO")
    void createMicroPost_shouldPersistAndReturnDto() {
        User author = createTestUser();
        CreateMicroPostRequest request = new CreateMicroPostRequest(
                "午后的一杯柠檬汽水，想把这份清爽分享给你。",
                List.of("https://cdn.example.com/micro/1.jpg", "https://cdn.example.com/micro/2.jpg"),
                Boolean.TRUE,
                null
        );

        MicroPostDTO result = microPostService.createMicroPost(author.getId(), request);

        assertThat(result.id()).isNotNull();
        assertThat(result.content()).isEqualTo(request.content());
        assertThat(result.images()).containsExactlyElementsOf(request.images());
        assertThat(result.author().id()).isEqualTo(author.getId());
        assertThat(result.visible()).isTrue();
        assertThat(result.pinned()).isTrue();

        assertThat(microPostRepository.findById(result.id()))
                .isPresent()
                .get()
                .extracting(post -> post.getContent())
                .isEqualTo(request.content());
    }

    @Test
    @DisplayName("分页查询应默认过滤隐藏随笔，可按需展示隐藏数据")
    void listMicroPosts_shouldRespectVisibilityFilter() {
        User author = createTestUser();
        microPostService.createMicroPost(author.getId(), new CreateMicroPostRequest(
                "晴朗天空下，骑行在河畔。",
                List.of(),
                null,
                null
        ));
        microPostService.createMicroPost(author.getId(), new CreateMicroPostRequest(
                "夜里写下的心事，暂时只想自己收藏。",
                List.of(),
                null,
                Boolean.FALSE
        ));

        PageResponse<MicroPostDTO> visibleOnly = microPostService.listMicroPosts(1, 10, false);
        assertThat(visibleOnly.records()).hasSize(1);
        assertThat(visibleOnly.records().get(0).visible()).isTrue();

        PageResponse<MicroPostDTO> includeHidden = microPostService.listMicroPosts(1, 10, true);
        assertThat(includeHidden.records()).hasSize(2);
        assertThat(includeHidden.records())
                .anyMatch(dto -> !dto.visible());
    }

    @Test
    @DisplayName("交互计数应随点赞与分享递增")
    void interactions_shouldIncreaseCounters() {
        User author = createTestUser();
        MicroPostDTO created = microPostService.createMicroPost(author.getId(), new CreateMicroPostRequest(
                "夜幕下的码头灯光格外温柔。",
                List.of(),
                null,
                null
        ));

        MicroPostDTO liked = microPostService.incrementLike(created.id());
        assertThat(liked.likeCount()).isEqualTo(created.likeCount() + 1);

        MicroPostDTO shared = microPostService.incrementShare(created.id());
        assertThat(shared.shareCount()).isEqualTo(created.shareCount() + 1);
    }
}
