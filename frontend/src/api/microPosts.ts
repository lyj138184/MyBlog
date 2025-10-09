import http from "./http";
import type {
  MicroPostItem,
  MicroPostPayload,
  MicroPostUpdatePayload,
  PageResult,
  VisibilityUpdatePayload,
} from "@/types";

export const fetchMicroPosts = (page = 1, size = 10) =>
  http.get<PageResult<MicroPostItem>>("/api/micro-posts", { params: { page, size } });

export const createMicroPost = (payload: MicroPostPayload) =>
  http.post<MicroPostItem>("/api/micro-posts", payload);

export const fetchAdminMicroPosts = (page = 1, size = 10) =>
  http.get<PageResult<MicroPostItem>>("/api/admin/micro-posts", { params: { page, size } });

export const updateAdminMicroPost = (id: number, payload: MicroPostUpdatePayload) =>
  http.put<MicroPostItem>(`/api/admin/micro-posts/${id}`, payload);

export const updateMicroPostVisibility = (id: number, payload: VisibilityUpdatePayload) =>
  http.patch<void>(`/api/admin/micro-posts/${id}/visibility`, payload);

export const deleteAdminMicroPost = (id: number) =>
  http.delete<void>(`/api/admin/micro-posts/${id}`);

export const likeMicroPost = (id: number) =>
  http.post<MicroPostItem>(`/api/micro-posts/${id}/like`);

export const shareMicroPost = (id: number) =>
  http.post<MicroPostItem>(`/api/micro-posts/${id}/share`);
