import { defineStore } from "pinia";
import { ref } from "vue";
import { login as loginRequest } from "@/api/auth";
import type { LoginResponse } from "@/types";

const TOKEN_KEY = "poetize_token";
const EXPIRES_KEY = "poetize_token_exp";

export const useUserStore = defineStore("user", () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY));
  const tokenExpiresAt = ref<number | null>(localStorage.getItem(EXPIRES_KEY) ? Number(localStorage.getItem(EXPIRES_KEY)) : null);
  const loading = ref(false);

  const login = async (username: string, password: string) => {
    loading.value = true;
    try {
      const res = await loginRequest({ username, password });
      const data: LoginResponse = res.data ?? res;
      token.value = data.token;
      tokenExpiresAt.value = Date.now() + data.expiresIn;
      localStorage.setItem(TOKEN_KEY, token.value);
      localStorage.setItem(EXPIRES_KEY, tokenExpiresAt.value.toString());
    } finally {
      loading.value = false;
    }
  };

  const logout = () => {
    token.value = null;
    tokenExpiresAt.value = null;
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(EXPIRES_KEY);
  };

  const isTokenValid = () => {
    return Boolean(token.value && tokenExpiresAt.value && tokenExpiresAt.value > Date.now());
  };

  return {
    token,
    tokenExpiresAt,
    loading,
    login,
    logout,
    isTokenValid,
  };
});
