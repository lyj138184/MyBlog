import http from "./http";
import type {
  Category,
  FriendLink,
  FriendLinkAdminItem,
  FriendLinkSavePayload,
  PageResult,
  SiteInfo,
  SiteInfoUpdatePayload,
  SiteSummary,
  Tag,
} from "@/types";

export const fetchCategories = () => http.get<Category[]>("/api/meta/categories");

export const fetchTags = () => http.get<Tag[]>("/api/meta/tags");

export const fetchSiteInfo = () => http.get<SiteInfo>("/api/meta/site-info");

export const fetchSiteSummary = () => http.get<SiteSummary>("/api/meta/summary");

export const fetchFriendLinks = (category?: string) =>
  http.get<FriendLink[]>("/api/meta/friend-links", { params: category ? { category } : undefined });

export const createCategory = (payload: { name: string; description?: string }) =>
  http.post<Category>("/api/admin/meta/categories", payload);

export const updateCategory = (id: number, payload: { name: string; description?: string }) =>
  http.put<Category>(`/api/admin/meta/categories/${id}`, payload);

export const deleteCategory = (id: number) => http.delete<void>(`/api/admin/meta/categories/${id}`);

export const createTag = (payload: { name: string }) => http.post<Tag>("/api/admin/meta/tags", payload);

export const updateTag = (id: number, payload: { name: string }) =>
  http.put<Tag>(`/api/admin/meta/tags/${id}`, payload);

export const deleteTag = (id: number) => http.delete<void>(`/api/admin/meta/tags/${id}`);

export const fetchAdminSiteInfo = () =>
  http.get<SiteInfo>("/api/admin/meta/site").then((res: any) => (res?.data ?? res) as SiteInfo);

export const updateAdminSiteInfo = (payload: SiteInfoUpdatePayload) =>
  http.put<SiteInfo>("/api/admin/meta/site", payload).then((res: any) => (res?.data ?? res) as SiteInfo);

export const fetchAdminFriendLinks = (params: { status?: string; page?: number; size?: number }) =>
  http
    .get<PageResult<FriendLinkAdminItem>>("/api/admin/friend-links", { params })
    .then((res: any) => (res?.data ?? res) as PageResult<FriendLinkAdminItem>);

export const createFriendLink = (payload: FriendLinkSavePayload) =>
  http
    .post<FriendLinkAdminItem>("/api/admin/friend-links", payload)
    .then((res: any) => (res?.data ?? res) as FriendLinkAdminItem);

export const updateFriendLink = (id: number, payload: FriendLinkSavePayload) =>
  http
    .put<FriendLinkAdminItem>(`/api/admin/friend-links/${id}`, payload)
    .then((res: any) => (res?.data ?? res) as FriendLinkAdminItem);

export const updateFriendLinkStatus = (id: number, status: string) =>
  http
    .post<FriendLinkAdminItem>(`/api/admin/friend-links/${id}/status`, { status })
    .then((res: any) => (res?.data ?? res) as FriendLinkAdminItem);

export const deleteFriendLink = (id: number) => http.delete<void>(`/api/admin/friend-links/${id}`);
