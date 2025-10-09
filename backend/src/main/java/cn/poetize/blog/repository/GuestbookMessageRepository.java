package cn.poetize.blog.repository;

import cn.poetize.blog.domain.guestbook.GuestbookMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestbookMessageRepository extends JpaRepository<GuestbookMessage, Long> {

    Page<GuestbookMessage> findByStatusOrderByCreateTimeDesc(String status, Pageable pageable);

    Page<GuestbookMessage> findAllByOrderByCreateTimeDesc(Pageable pageable);
}
