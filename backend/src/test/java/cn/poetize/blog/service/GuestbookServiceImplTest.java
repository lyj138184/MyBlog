package cn.poetize.blog.service;

import cn.poetize.blog.ServiceTestSupport;
import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.service.dto.CreateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.GuestbookMessageDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateGuestbookStatusRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@link GuestbookService} 的集成测试，检验留言墙的创建与筛选逻辑。
 */
class GuestbookServiceImplTest extends ServiceTestSupport {

    @Autowired
    private GuestbookService guestbookService;

    @Test
    @DisplayName("创建留言应填充默认状态并返回完整数据")
    void createMessage_shouldPersistWithDefaultStatus() {
        User author = createTestUser();
        CreateGuestbookMessageRequest request = new CreateGuestbookMessageRequest(
                "旅人",
                "visitor@example.com",
                "https://traveler.blog",
                "在这抬头看见的色彩让人心动。",
                "#8ad4ff"
        );

        GuestbookMessageDTO message = guestbookService.createMessage(author.getId(), request, "127.0.0.1");

        assertThat(message.id()).isNotNull();
        assertThat(message.nickname()).isEqualTo(request.nickname());
        assertThat(message.status()).isEqualTo("PUBLISHED");
        assertThat(message.userId()).isEqualTo(author.getId());
    }

    @Test
    @DisplayName("留言列表应默认仅返回已发布记录，可通过 ALL 查看全部状态")
    void listMessages_shouldFilterByStatus() {
        CreateGuestbookMessageRequest publishedReq = new CreateGuestbookMessageRequest(
                "Sara",
                "sara@example.com",
                null,
                "欢迎来到留言墙，写下此刻想说的话。",
                "#5ad1b5"
        );
        guestbookService.createMessage(null, publishedReq, "198.51.100.10");

        CreateGuestbookMessageRequest reviewReq = new CreateGuestbookMessageRequest(
                "小夜灯",
                "lamp@example.com",
                null,
                "管理员审核前暂不公开的留言。",
                "#f9c85c"
        );
        GuestbookMessageDTO pending = guestbookService.createMessage(null, reviewReq, "203.0.113.9");
        guestbookService.updateStatus(pending.id(), new UpdateGuestbookStatusRequest("REVIEW"));

        PageResponse<GuestbookMessageDTO> publishedOnly = guestbookService.listMessages(1, 10, null);
        assertThat(publishedOnly.records()).hasSize(1);
        assertThat(publishedOnly.records().get(0).nickname()).isEqualTo("Sara");

        PageResponse<GuestbookMessageDTO> allStatuses = guestbookService.listMessages(1, 10, "ALL");
        assertThat(allStatuses.records()).hasSize(2);
        assertThat(allStatuses.records())
                .anyMatch(message -> "REVIEW".equals(message.status()));
    }

    @Test
    @DisplayName("更新不存在的留言状态应抛出 EntityNotFoundException")
    void updateStatus_withUnknownId_shouldThrow() {
        assertThatThrownBy(() -> guestbookService.updateStatus(9999L, new UpdateGuestbookStatusRequest("PUBLISHED")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Guestbook message not found");
    }
}
