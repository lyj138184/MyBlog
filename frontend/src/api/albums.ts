import http from "./http";
import type { AlbumItem, AlbumPayload, PhotoItem, PhotoPayload } from "@/types";

export const fetchAlbums = (category?: string) =>
  http.get<AlbumItem[]>("/api/albums", { params: { category } });

export const fetchAlbumPhotos = (albumId: number) =>
  http.get<PhotoItem[]>(`/api/albums/${albumId}/photos`);

export const fetchAdminAlbums = (category?: string) =>
  http.get<AlbumItem[]>("/api/admin/albums", { params: { category } });

export const createAdminAlbum = (payload: AlbumPayload) =>
  http.post<AlbumItem>("/api/admin/albums", payload);

export const updateAdminAlbum = (id: number, payload: AlbumPayload) =>
  http.put<AlbumItem>(`/api/admin/albums/${id}`, payload);

export const deleteAdminAlbum = (id: number) =>
  http.delete<void>(`/api/admin/albums/${id}`);

export const fetchAdminPhotos = (albumId: number) =>
  http.get<PhotoItem[]>(`/api/admin/albums/${albumId}/photos`);

export const createAdminPhoto = (albumId: number, payload: PhotoPayload) =>
  http.post<PhotoItem>(`/api/admin/albums/${albumId}/photos`, payload);

export const updateAdminPhoto = (photoId: number, payload: PhotoPayload) =>
  http.put<PhotoItem>(`/api/admin/albums/photos/${photoId}`, payload);

export const deleteAdminPhoto = (photoId: number) =>
  http.delete<void>(`/api/admin/albums/photos/${photoId}`);
