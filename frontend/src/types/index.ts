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

export interface HomeCategoryGroup {
  categoryId: number;
  categoryName: string;
  description?: string;
  articles: ArticleListItem[];
}

export interface MicroPostItem {
  id: number;
  author?: Author;
  content: string;
  images: string[];
  likeCount: number;
  commentCount: number;
  shareCount: number;
  pinned: boolean;
  visible: boolean;
  createTime: string;
}

export interface MicroPostPayload {
  content: string;
  images?: string[];
  pinned?: boolean;
  visible?: boolean;
}

export interface MicroPostUpdatePayload extends MicroPostPayload {}

export interface VisibilityUpdatePayload {
  visible: boolean;
}

export interface AlbumItem {
  id: number;
  title: string;
  description?: string;
  coverImage?: string;
  category?: string;
  displayOrder: number;
  visible: boolean;
  photoCount: number;
  createTime: string;
}

export interface PhotoItem {
  id: number;
  albumId: number;
  url: string;
  title?: string;
  description?: string;
  takenAt?: string;
  createTime: string;
}

export interface AlbumPayload {
  title: string;
  description?: string;
  coverImage?: string;
  category?: string;
  displayOrder?: number;
  visible?: boolean;
}

export interface PhotoPayload {
  albumId: number;
  url: string;
  title?: string;
  description?: string;
  takenAt?: string;
}

export interface GuestbookMessageItem {
  id: number;
  userId?: number | null;
  nickname: string;
  email?: string;
  website?: string;
  content: string;
  bubbleColor?: string;
  status: string;
  createTime: string;
}

export interface GuestbookMessagePayload {
  nickname: string;
  email?: string;
  website?: string;
  content: string;
  bubbleColor?: string;
}

export interface GuestbookMessageUpdatePayload extends GuestbookMessagePayload {}

export interface GuestbookStatusPayload {
  status: string;
}

export interface MediaResourceDTO {
  id: number;
  originalName?: string;
  storedName?: string;
  url: string;
  storagePlatform?: string;
  contentType?: string;
  sizeBytes?: number;
  createTime?: string;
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
  email?: string;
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
