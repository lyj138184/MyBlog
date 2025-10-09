package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.article.Article;
import cn.poetize.blog.domain.comment.Comment;
import cn.poetize.blog.domain.comment.CommentStatus;
import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.ArticleRepository;
import cn.poetize.blog.repository.CommentRepository;
import cn.poetize.blog.repository.UserRepository;
import cn.poetize.blog.service.CommentAdminService;
import cn.poetize.blog.service.dto.CommentAdminDTO;
import cn.poetize.blog.service.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CommentAdminServiceImpl implements CommentAdminService {

    private static final int MAX_PAGE_SIZE = 50;

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    public CommentAdminServiceImpl(CommentRepository commentRepository,
                                   ArticleRepository articleRepository,
                                   UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CommentAdminDTO> listComments(String status, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createTime"));

        Page<Comment> commentPage;
        if (status != null && !status.isBlank()) {
            CommentStatus commentStatus = parseStatus(status);
            commentPage = commentRepository.findAllByStatus(commentStatus, pageable);
        } else {
            commentPage = commentRepository.findAll(pageable);
        }

        if (commentPage.isEmpty()) {
            return new PageResponse<>(commentPage.getTotalElements(), safePage + 1, safeSize, commentPage.getTotalPages(), Collections.emptyList());
        }

        List<Comment> comments = commentPage.getContent();
        Set<Long> articleIds = comments.stream().map(Comment::getArticleId).collect(Collectors.toSet());
        Set<Long> userIds = comments.stream().map(Comment::getUserId).collect(Collectors.toSet());

        Map<Long, Article> articleMap = articleRepository.findAllById(articleIds).stream()
                .collect(Collectors.toMap(Article::getId, Function.identity()));
        Map<Long, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        List<CommentAdminDTO> records = comments.stream()
                .map(comment -> toAdminDTO(comment, articleMap.get(comment.getArticleId()), userMap.get(comment.getUserId())))
                .toList();

        return new PageResponse<>(
                commentPage.getTotalElements(),
                safePage + 1,
                safeSize,
                commentPage.getTotalPages(),
                records
        );
    }

    @Override
    @Transactional
    public CommentAdminDTO updateCommentStatus(Long id, String status) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        CommentStatus newStatus = parseStatus(status);
        comment.setStatus(newStatus);
        Comment saved = commentRepository.save(comment);
        Article article = articleRepository.findById(saved.getArticleId()).orElse(null);
        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toAdminDTO(saved, article, user);
    }

    @Override
    @Transactional
    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new IllegalArgumentException("Comment not found");
        }
        commentRepository.deleteById(id);
    }

    private CommentStatus parseStatus(String status) {
        try {
            return CommentStatus.valueOf(status.toUpperCase());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid comment status: " + status);
        }
    }

    private CommentAdminDTO toAdminDTO(Comment comment, Article article, User user) {
        String articleTitle = article != null ? article.getTitle() : null;
        String nickname = user != null ? user.getNickname() : null;
        return new CommentAdminDTO(
                comment.getId(),
                comment.getArticleId(),
                articleTitle,
                comment.getUserId(),
                nickname,
                comment.getParentId(),
                comment.getStatus() != null ? comment.getStatus().name() : null,
                comment.getContent(),
                comment.getCreateTime()
        );
    }
}
