export interface Category {
  id: number;
  name: string;
  description?: string;
}

export interface Tag {
  id: number;
  name: string;
}

export interface FriendLink {
  id: number;
  siteName: string;
  siteUrl: string;
  avatarUrl?: string;
  description?: string;
  priority?: number;
  category?: string;
  subscribe: boolean;
}

export interface ArticleListItem {
  id: number;
  title: string;
  summary: string;
  coverImage?: string;
  views: number;
  likes: number;
  publishTime?: string;
  author?: Author;
  category?: Category;
  tags: Tag[];
  isTop?: boolean;
}

export interface ArticleDetail {
  id: number;
  title: string;
  content: string;
  summary: string;
  coverImage?: string;
  views: number;
  likes: number;
  publishTime?: string;
  author?: Author;
  category?: Category;
  tags: Tag[];
  isTop?: boolean;
  status?: string;
  allowComment?: boolean;
}

export interface Author {
  id: number;
  nickname?: string;
  avatar?: string;
}

export interface ArticleArchive {
  month: string;
  articles: ArticleListItem[];
}

export interface CommentItem {
  id: number;
  content: string;
  createTime: string;
  author?: Author;
  replies: CommentItem[];
}

export interface CommentAdminItem {
  id: number;
  articleId: number;
  articleTitle?: string;
  userId: number;
  userNickname?: string;
  parentId?: number;
  status: string;
  content: string;
  createTime: string;
}

export interface ArticleAdminItem {
  id: number;
  title: string;
  status?: string;
  isTop?: boolean;
  allowComment?: boolean;
  publishTime?: string;
  createTime?: string;
  views: number;
  likes: number;
  category?: Category;
  tags: Tag[];
}

export interface ArticleSaveRequest {
  title: string;
  content: string;
  summary?: string;
  coverImage?: string;
  categoryId?: number;
  status: string;
  allowComment?: boolean;
  isTop?: boolean;
  tagIds?: number[];
}

export interface PageResult<T> {
  total: number;
  page: number;
  size: number;
  totalPages: number;
  records: T[];
}

export interface LoginResponse {
  token: string;
  expiresIn: number;
}

export interface SiteInfo {
  webName: string;
  webTitle: string;
  slogan?: string;
  description?: string;
  logoUrl?: string;
  avatarUrl?: string;
  backgroundImage?: string;
  notices: string[];
  randomCovers: string[];
  extra: Record<string, unknown>;
  storeTypes: Record<string, unknown> | null;
  enableSubscribe: boolean;
}

export interface SiteSummary {
  totalArticles: number;
  totalViews: number;
  totalCategories: number;
  totalTags: number;
  totalComments: number;
  todayPv: number;
  todayUv: number;
}

export interface SiteInfoUpdatePayload {
  webName: string;
  webTitle: string;
  slogan?: string;
  description?: string;
  logoUrl?: string;
  avatarUrl?: string;
  backgroundImage?: string;
  notices: string[];
  randomCovers: string[];
  ext?: Record<string, unknown>;
  storeTypes?: Record<string, unknown>;
  enableSubscribe?: boolean;
}

export interface FriendLinkAdminItem extends FriendLink {
  status: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface FriendLinkSavePayload {
  siteName: string;
  siteUrl: string;
  avatarUrl?: string;
  description?: string;
  priority?: number;
  category: string;
  subscribe?: boolean;
}
