import http from "./http";
import type {
  ArticleListItem,
  ArticleDetail,
  ArticleArchive,
  ArticleAdminItem,
  ArticleSaveRequest,
  CommentItem,
  CommentAdminItem,
  HomeCategoryGroup,
  PageResult,
} from "@/types";

export const fetchTopArticles = (limit = 3) =>
  http.get<ArticleListItem[]>("/api/home/top-articles", { params: { limit } });

export const fetchGroupedHomeArticles = (limit = 4) =>
  http.get<HomeCategoryGroup[]>("/api/home/grouped-articles", { params: { limit } });

export const fetchHomeArticles = (params: { categoryId?: number; tagId?: number; page?: number; size?: number }) =>
  http.get<PageResult<ArticleListItem>>("/api/articles", { params });

export const fetchPopularArticles = (limit = 5) =>
  http.get<ArticleListItem[]>("/api/articles/hot", { params: { limit } });

export const fetchLatestArticles = (limit = 5) =>
  http.get<ArticleListItem[]>("/api/articles/latest", { params: { limit } });

export const fetchArticleDetail = (id: number) => http.get<ArticleDetail>(`/api/articles/${id}`);

export const fetchSearchArticles = (params: { keyword: string; page?: number; size?: number }) =>
  http.get<PageResult<ArticleListItem>>("/api/articles/search", { params });

export const fetchArticleComments = (id: number) => http.get<CommentItem[]>(`/api/articles/${id}/comments`);

export const postArticleComment = (id: number, payload: { content: string; parentId?: number }) =>
  http.post<CommentItem>(`/api/articles/${id}/comments`, payload);

export const replyArticleComment = (articleId: number, commentId: number, payload: { content: string }) =>
  http.post<CommentItem>(`/api/articles/${articleId}/comments/${commentId}/reply`, payload);

export const increaseArticleView = (id: number) => http.post<void>(`/api/articles/${id}/view`);

export const fetchArchives = () => http.get<ArticleArchive[]>("/api/articles/archives");

export const fetchAdminArticles = (params: { status?: string; page?: number; size?: number }) =>
  http.get<PageResult<ArticleAdminItem>>("/api/admin/articles", { params });

export const fetchAdminArticleDetail = (id: number) => http.get<ArticleDetail>(`/api/admin/articles/${id}`);

export const createAdminArticle = (payload: ArticleSaveRequest) => http.post<ArticleDetail>("/api/admin/articles", payload);

export const updateAdminArticle = (id: number, payload: ArticleSaveRequest) =>
  http.put<ArticleDetail>(`/api/admin/articles/${id}`, payload);

export const deleteAdminArticle = (id: number) => http.delete<void>(`/api/admin/articles/${id}`);

export const fetchAdminComments = (params: { status?: string; page?: number; size?: number }) =>
  http.get<PageResult<CommentAdminItem>>("/api/admin/comments", { params });

export const setCommentStatus = (id: number, status: string) =>
  http.post<CommentAdminItem>(`/api/admin/comments/${id}/status`, { status });

export const deleteComment = (id: number) => http.delete<void>(`/api/admin/comments/${id}`);
