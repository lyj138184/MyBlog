<template>
  <div class="home">
    <HeroBanner />
    <div class="container home__intro">
      <HomeStatsRibbon :summary="metaStore.siteSummary" />
    </div>
    <div class="container home__layout">
      <section class="home__main">
        <TopArticles v-if="topArticles.length" :articles="topArticles" />
        <el-skeleton v-if="loadingGroups" :rows="6" animated />
        <template v-else>
          <HomeArticlePreviewSection v-for="group in groupedArticles" :key="group.categoryId" :group="group" />
          <el-empty v-if="!groupedArticles.length" description="暂未发布内容" />
        </template>
      </section>

      <aside class="home__sidebar">
        <SidebarProfile />
        <SidebarRecommendation />
        <SidebarFriendLinkButton />
        <SidebarNotice />
        <el-skeleton v-if="loadingSidebar && !popularArticles.length" :rows="4" animated />
        <template v-else>
          <SidebarHotList title="热门推荐" :articles="popularArticles" />
          <SidebarHotList title="最新发布" :articles="latestArticles" />
        </template>
        <SidebarTagCloud :tags="metaStore.tags" />
        <SidebarFriendLinks :links="metaStore.friendLinks" />
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
// 首页视图：加载置顶文章、分类聚合内容以及侧边栏数据。
import { onMounted, ref } from 'vue';
import HeroBanner from '@/components/home/HeroBanner.vue';
import TopArticles from '@/components/home/TopArticles.vue';
import HomeStatsRibbon from '@/components/home/HomeStatsRibbon.vue';
import HomeArticlePreviewSection from '@/components/home/HomeArticlePreviewSection.vue';
import SidebarProfile from '@/components/sidebar/SidebarProfile.vue';
import SidebarNotice from '@/components/sidebar/SidebarNotice.vue';
import SidebarHotList from '@/components/sidebar/SidebarHotList.vue';
import SidebarTagCloud from '@/components/sidebar/SidebarTagCloud.vue';
import SidebarFriendLinks from '@/components/sidebar/SidebarFriendLinks.vue';
import SidebarRecommendation from '@/components/sidebar/SidebarRecommendation.vue';
import SidebarFriendLinkButton from '@/components/sidebar/SidebarFriendLinkButton.vue';
import { fetchGroupedHomeArticles, fetchPopularArticles, fetchLatestArticles, fetchTopArticles } from '@/api/articles';
import type { ArticleListItem, HomeCategoryGroup } from '@/types';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

const topArticles = ref<ArticleListItem[]>([]);
const groupedArticles = ref<HomeCategoryGroup[]>([]);
const popularArticles = ref<ArticleListItem[]>([]);
const latestArticles = ref<ArticleListItem[]>([]);

const loadingGroups = ref(false);
const loadingSidebar = ref(false);

// 获取置顶文章
const loadTopArticles = async () => {
  const response = await fetchTopArticles(3);
  topArticles.value = (response.data ?? response) as ArticleListItem[];
};

// 拉取分类聚合文章数据
const loadGroupedArticles = async () => {
  loadingGroups.value = true;
  try {
    const response = await fetchGroupedHomeArticles(4);
    groupedArticles.value = (response.data ?? response) as HomeCategoryGroup[];
  } finally {
    loadingGroups.value = false;
  }
};

// 加载侧边栏热门与最新文章
const loadSidebarData = async () => {
  loadingSidebar.value = true;
  try {
    const [popularRes, latestRes] = await Promise.all([fetchPopularArticles(), fetchLatestArticles()]);
    popularArticles.value = (popularRes.data ?? popularRes) as ArticleListItem[];
    latestArticles.value = (latestRes.data ?? latestRes) as ArticleListItem[];
  } finally {
    loadingSidebar.value = false;
  }
};

onMounted(async () => {
  if (!metaStore.initialized) {
    await metaStore.loadMeta();
  }
  await Promise.all([loadTopArticles(), loadSidebarData(), loadGroupedArticles()]);
});
</script>

<style scoped>
.home__intro {
  margin-bottom: 36px;
}

.home__layout {
  display: grid;
  gap: 32px;
}

.home__main {
  min-width: 0;
}

.home__sidebar {
  min-width: 0;
}

@media (min-width: 1200px) {
  .home__layout {
    grid-template-columns: minmax(0, 2fr) minmax(280px, 1fr);
  }
}
</style>
