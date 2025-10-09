package cn.poetize.blog.repository;

import cn.poetize.blog.domain.site.SiteStatisticsDaily;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Repository for retrieving high level daily statistics snapshots.
 */
public interface SiteStatisticsDailyRepository extends JpaRepository<SiteStatisticsDaily, LocalDate> {

    Optional<SiteStatisticsDaily> findTopByOrderByStatDateDesc();
}
