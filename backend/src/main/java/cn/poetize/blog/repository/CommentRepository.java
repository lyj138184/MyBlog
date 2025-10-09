package cn.poetize.blog.repository;

import cn.poetize.blog.domain.comment.Comment;
import cn.poetize.blog.domain.comment.CommentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByArticleIdOrderByCreateTimeAsc(Long articleId);

    long countByStatus(CommentStatus status);

    Page<Comment> findAllByStatus(CommentStatus status, Pageable pageable);
}
