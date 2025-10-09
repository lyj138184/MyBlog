package cn.poetize.blog.mapper;

import cn.poetize.blog.domain.site.SiteSetting;
import cn.poetize.blog.mapper.entity.SiteSettingDO;
import cn.poetize.blog.repository.SiteSettingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证 MyBatis-Plus 基础查询能力，确保后续迁移可用。
 */
@SpringBootTest(properties = "app.mybatis.enabled=true")
@Transactional
class SiteSettingMapperTest {

    @Autowired
    private SiteSettingRepository siteSettingRepository;

    @Autowired
    private SiteSettingMapper siteSettingMapper;

    @Test
    @DisplayName("MyBatis-Plus 能查询到由 JPA 保存的数据")
    void selectById_shouldReturnPersistedRecord() {
        SiteSetting setting = new SiteSetting();
        setting.setWebName("POETIZE TEST");
        setting.setWebTitle("POETIZE TEST TITLE");
        setting.setSlogan("测试标语");
        setting.setDescription("MyBatis-Plus smoke test");
        setting.setCreatedAt(LocalDateTime.now());
        setting.setUpdatedAt(LocalDateTime.now());
        SiteSetting saved = siteSettingRepository.save(setting);

        SiteSettingDO record = siteSettingMapper.selectById(saved.getId());
        assertThat(record).isNotNull();
        assertThat(record.getWebName()).isEqualTo(setting.getWebName());
        assertThat(record.getWebTitle()).isEqualTo(setting.getWebTitle());
    }
}
