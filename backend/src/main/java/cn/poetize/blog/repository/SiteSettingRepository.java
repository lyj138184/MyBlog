package cn.poetize.blog.repository;

import cn.poetize.blog.domain.site.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository exposing the active site level configuration.
 */
public interface SiteSettingRepository extends JpaRepository<SiteSetting, Long> {

    /**
     * Returns the latest updated settings row as the active configuration.
     */
    Optional<SiteSetting> findTopByOrderByUpdatedAtDesc();
}
