import http from "./http";
import type { LoginResponse } from "@/types";

export const login = (payload: { username: string; password: string }) =>
  http.post<LoginResponse>("/api/auth/login", payload);

export const register = (payload: { username: string; password: string; email?: string; nickname?: string }) =>
  http.post<LoginResponse>("/api/auth/register", payload);
