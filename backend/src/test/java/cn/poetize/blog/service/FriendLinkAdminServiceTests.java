package cn.poetize.blog.service;

import cn.poetize.blog.domain.site.FriendLinkStatus;
import cn.poetize.blog.repository.FriendLinkRepository;
import cn.poetize.blog.service.dto.FriendLinkAdminDTO;
import cn.poetize.blog.service.dto.FriendLinkSaveRequest;
import cn.poetize.blog.service.dto.FriendLinkStatusUpdateRequest;
import cn.poetize.blog.service.dto.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class FriendLinkAdminServiceTests {

    @Autowired
    private FriendLinkAdminService friendLinkAdminService;

    @Autowired
    private FriendLinkRepository friendLinkRepository;

    @BeforeEach
    void clean() {
        friendLinkRepository.deleteAll();
    }

    @Test
    void shouldCreateApproveAndListFriendLink() {
        FriendLinkSaveRequest createRequest = new FriendLinkSaveRequest(
                "Poetize Hub",
                "https://poetize.cn",
                "https://poetize.cn/logo.png",
                "原创作品聚集地",
                10,
                "FRIEND",
                true
        );

        FriendLinkAdminDTO created = friendLinkAdminService.createFriendLink(createRequest);
        assertThat(created.siteName()).isEqualTo("Poetize Hub");
        assertThat(created.status()).isEqualTo(FriendLinkStatus.PENDING);

        FriendLinkAdminDTO approved = friendLinkAdminService.updateFriendLinkStatus(
                created.id(),
                new FriendLinkStatusUpdateRequest("APPROVED")
        );
        assertThat(approved.status()).isEqualTo(FriendLinkStatus.APPROVED);

        PageResponse<FriendLinkAdminDTO> page = friendLinkAdminService.listFriendLinks("APPROVED", 1, 10);
        assertThat(page.records()).hasSize(1);
        assertThat(page.records().getFirst().siteUrl()).isEqualTo("https://poetize.cn");
    }
}
