import http from "./http";
import type { MediaResourceDTO, PageResult } from "@/types";

/** 上传媒体资源 */
export const uploadMedia = (file: File) => {
  const formData = new FormData();
  formData.append("file", file);
  return http.post<MediaResourceDTO>("/api/admin/media/upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
};

/** 分页查询资源 */
export const fetchMediaList = (page = 1, size = 12, platform?: string, keyword?: string) =>
  http.get<PageResult<MediaResourceDTO>>("/api/admin/media", { params: { page, size, platform, keyword } });

/** 删除资源 */
export const deleteMedia = (id: number) => http.delete<void>(`/api/admin/media/${id}`);
