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

/**
 * 文章业务接口，提供文章展示与后台管理能力。
 */
public interface ArticleService {

    /** 分页查询已发布文章 */
    PageResponse<ArticleListItemDTO> getPublishedArticles(Long categoryId, Long tagId, int page, int size);

    /** 获取热门文章 */
    List<ArticleSummaryDTO> getPopularArticles(int limit);

    /** 获取最新文章 */
    List<ArticleSummaryDTO> getLatestArticles(int limit);

    /** 获取文章详情 */
    ArticleDetailDTO getArticleDetail(Long articleId);

    /** 获取文章评论 */
    List<CommentDTO> getArticleComments(Long articleId);

    /** 增加阅读量 */
    void increaseArticleView(Long articleId);

    /** 获取归档数据 */
    List<ArchiveDTO> getArticleArchives();

    /** 新增评论 */
    CommentDTO addComment(Long articleId, Long userId, CreateCommentRequest request);

    /** 回复评论 */
    CommentDTO replyToComment(Long articleId, Long commentId, Long userId, CreateCommentRequest request);

    /** 后台分页查询文章 */
    PageResponse<ArticleAdminListItemDTO> getArticlesForAdmin(String status, int page, int size);

    /** 后台查看文章详情 */
    ArticleDetailDTO getArticleDetailForAdmin(Long articleId);

    /** 后台创建文章 */
    ArticleDetailDTO createArticle(Long userId, ArticleSaveRequest request);

    /** 后台更新文章 */
    ArticleDetailDTO updateArticle(Long articleId, Long userId, ArticleSaveRequest request);

    /** 后台删除文章 */
    void deleteArticle(Long articleId);

    /** 搜索文章 */
    PageResponse<ArticleListItemDTO> searchArticles(String keyword, int page, int size);
}
