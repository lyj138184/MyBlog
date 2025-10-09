import http from "./http";
import type {
  GuestbookMessageItem,
  GuestbookMessagePayload,
  GuestbookMessageUpdatePayload,
  GuestbookStatusPayload,
  PageResult,
} from "@/types";

export const fetchGuestbookMessages = (page = 1, size = 50) =>
  http.get<PageResult<GuestbookMessageItem>>("/api/guestbook/messages", { params: { page, size } });

export const createGuestbookMessage = (payload: GuestbookMessagePayload) =>
  http.post<GuestbookMessageItem>("/api/guestbook/messages", payload);

export const fetchAdminGuestbookMessages = (page = 1, size = 30, status = "ALL") =>
  http.get<PageResult<GuestbookMessageItem>>("/api/admin/guestbook/messages", {
    params: { page, size, status },
  });

export const updateAdminGuestbookMessage = (id: number, payload: GuestbookMessageUpdatePayload) =>
  http.put<GuestbookMessageItem>(`/api/admin/guestbook/messages/${id}`, payload);

export const updateAdminGuestbookStatus = (id: number, payload: GuestbookStatusPayload) =>
  http.post<GuestbookMessageItem>(`/api/admin/guestbook/messages/${id}/status`, payload);

export const deleteAdminGuestbookMessage = (id: number) =>
  http.delete<void>(`/api/admin/guestbook/messages/${id}`);
