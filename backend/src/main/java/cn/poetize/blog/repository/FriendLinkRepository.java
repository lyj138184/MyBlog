package cn.poetize.blog.repository;

import cn.poetize.blog.domain.site.FriendLink;
import cn.poetize.blog.domain.site.FriendLinkStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for curated friend links and external resources.
 */
public interface FriendLinkRepository extends JpaRepository<FriendLink, Long> {

    List<FriendLink> findByStatusOrderByPriorityAscCreatedAtDesc(FriendLinkStatus status);

    List<FriendLink> findByStatusAndCategoryOrderByPriorityAscCreatedAtDesc(FriendLinkStatus status, String category);

    Page<FriendLink> findByStatus(FriendLinkStatus status, Pageable pageable);
}
