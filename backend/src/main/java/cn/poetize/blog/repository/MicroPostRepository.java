package cn.poetize.blog.repository;

import cn.poetize.blog.domain.micro.MicroPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MicroPostRepository extends JpaRepository<MicroPost, Long> {

    Page<MicroPost> findAllByVisibleTrueOrderByCreateTimeDesc(Pageable pageable);
}
