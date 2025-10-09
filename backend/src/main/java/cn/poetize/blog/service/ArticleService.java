package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.ArticleAdminListItemDTO;
import cn.poetize.blog.service.dto.ArticleDetailDTO;
import cn.poetize.blog.service.dto.ArticleListItemDTO;
import cn.poetize.blog.service.dto.ArticleSaveRequest;
import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.ArchiveDTO;
import cn.poetize.blog.service.dto.CommentDTO;
import cn.poetize.blog.service.dto.CreateCommentRequest;
import cn.poetize.blog.service.dto.PageResponse;

import java.util.List;

public interface ArticleService {

    PageResponse<ArticleListItemDTO> getPublishedArticles(Long categoryId, Long tagId, int page, int size);

    List<ArticleSummaryDTO> getPopularArticles(int limit);

    List<ArticleSummaryDTO> getLatestArticles(int limit);

    ArticleDetailDTO getArticleDetail(Long articleId);

    List<CommentDTO> getArticleComments(Long articleId);

    void increaseArticleView(Long articleId);

    List<ArchiveDTO> getArticleArchives();

    CommentDTO addComment(Long articleId, Long userId, CreateCommentRequest request);

    CommentDTO replyToComment(Long articleId, Long commentId, Long userId, CreateCommentRequest request);

    // Admin operations
    PageResponse<ArticleAdminListItemDTO> getArticlesForAdmin(String status, int page, int size);

    ArticleDetailDTO getArticleDetailForAdmin(Long articleId);

    ArticleDetailDTO createArticle(Long userId, ArticleSaveRequest request);

    ArticleDetailDTO updateArticle(Long articleId, Long userId, ArticleSaveRequest request);

    void deleteArticle(Long articleId);

    PageResponse<ArticleListItemDTO> searchArticles(String keyword, int page, int size);
}
