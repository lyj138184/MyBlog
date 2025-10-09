package cn.poetize.blog.repository;

import cn.poetize.blog.domain.storage.MediaResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 媒体资源仓储接口。
 */
public interface MediaResourceRepository extends JpaRepository<MediaResource, Long> {

    Page<MediaResource> findByStoragePlatformContainingIgnoreCaseAndOriginalNameContainingIgnoreCase(String storagePlatform,
                                                                                                     String originalName,
                                                                                                     Pageable pageable);
}
