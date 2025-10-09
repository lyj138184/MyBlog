import { defineStore } from "pinia";
import { computed, ref } from "vue";
import type { Category, FriendLink, SiteInfo, SiteSummary, Tag } from "@/types";
import {
  fetchCategories,
  fetchFriendLinks,
  fetchSiteInfo,
  fetchSiteSummary,
  fetchTags,
} from "@/api/meta";

/**
 * Centralized container for global site meta data (categories, tags, banners, etc.).
 */
export const useMetaStore = defineStore("meta", () => {
  const loading = ref(false);
  const initialized = ref(false);

  const siteInfo = ref<SiteInfo | null>(null);
  const siteSummary = ref<SiteSummary | null>(null);
  const categories = ref<Category[]>([]);
  const tags = ref<Tag[]>([]);
  const friendLinks = ref<FriendLink[]>([]);

  const notices = computed(() => siteInfo.value?.notices ?? []);
  const heroBackground = computed(() => siteInfo.value?.backgroundImage || siteInfo.value?.randomCovers[0] || "");

  const loadMeta = async (force = false) => {
    if (loading.value || (initialized.value && !force)) {
      return;
    }
    loading.value = true;
    try {
      const [infoRes, summaryRes, categoriesRes, tagsRes, linksRes] = await Promise.all([
        fetchSiteInfo(),
        fetchSiteSummary(),
        fetchCategories(),
        fetchTags(),
        fetchFriendLinks(),
      ]);
      siteInfo.value = (infoRes.data ?? infoRes) as SiteInfo;
      siteSummary.value = (summaryRes.data ?? summaryRes) as SiteSummary;
      categories.value = (categoriesRes.data ?? categoriesRes) as Category[];
      tags.value = (tagsRes.data ?? tagsRes) as Tag[];
      friendLinks.value = (linksRes.data ?? linksRes) as FriendLink[];
      initialized.value = true;
    } finally {
      loading.value = false;
    }
  };

  const reloadFriendLinks = async (category?: string) => {
    const response = await fetchFriendLinks(category);
    friendLinks.value = (response.data ?? response) as FriendLink[];
  };

  return {
    loading,
    initialized,
    siteInfo,
    siteSummary,
    categories,
    tags,
    friendLinks,
    notices,
    heroBackground,
    loadMeta,
    reloadFriendLinks,
  };
});
