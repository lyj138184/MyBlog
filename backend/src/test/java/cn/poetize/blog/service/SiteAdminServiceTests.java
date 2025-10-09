package cn.poetize.blog.service;

import cn.poetize.blog.domain.site.SiteSetting;
import cn.poetize.blog.repository.SiteSettingRepository;
import cn.poetize.blog.service.dto.SiteInfoDTO;
import cn.poetize.blog.service.dto.SiteInfoUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class SiteAdminServiceTests {

    @Autowired
    private SiteAdminService siteAdminService;

    @Autowired
    private SiteSettingRepository siteSettingRepository;

    @BeforeEach
    void setUp() {
        siteSettingRepository.deleteAll();
        SiteSetting setting = new SiteSetting();
        setting.setWebName("Poetize");
        setting.setWebTitle("Old Poetize");
        setting.setSlogan("old slogan");
        setting.setDescription("old description");
        setting.setLogoUrl("https://old/logo.png");
        setting.setAvatarUrl("https://old/avatar.png");
        setting.setBackgroundImage("https://old/bg.png");
        setting.setNotices("[]");
        setting.setRandomCover("[]");
        setting.setExt("{}");
        setting.setStoreTypes("{}");
        setting.setEnableSubscribe(true);
        setting.setCreatedAt(LocalDateTime.now());
        setting.setUpdatedAt(LocalDateTime.now());
        siteSettingRepository.save(setting);
    }

    @Test
    void shouldUpdateSiteInfo() {
        SiteInfoUpdateRequest request = new SiteInfoUpdateRequest(
                "Poetize+", "New Poetize", "new slogan", "new description",
                "https://new/logo.png", "https://new/avatar.png", "https://new/bg.png",
                List.of("公告1", "公告2"), List.of("cover1.png", "cover2.png"),
                Map.of("github", "https://github.com/poetize"),
                Map.of("local", true),
                false
        );

        SiteInfoDTO updated = siteAdminService.updateSiteInfo(request);

        assertThat(updated.webName()).isEqualTo("Poetize+");
        assertThat(updated.webTitle()).isEqualTo("New Poetize");
        assertThat(updated.notices()).containsExactly("公告1", "公告2");
        assertThat(updated.randomCovers()).containsExactly("cover1.png", "cover2.png");
        assertThat(updated.extra().get("github").asText()).isEqualTo("https://github.com/poetize");
        assertThat(updated.storeTypes().get("local").asBoolean()).isTrue();
        assertThat(updated.enableSubscribe()).isFalse();
    }
}
