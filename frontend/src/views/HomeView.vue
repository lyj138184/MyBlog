<template>
  <div class="home">
    <HeroBanner />
    <div class="container home__layout">
      <section class="home__main">
        <TopArticles :articles="topArticles" />
        <el-skeleton v-if="loadingMain" :rows="6" animated />
        <template v-else>
          <ArticleCard v-for="article in articles" :key="article.id" :article="article" />
          <el-empty v-if="!articles.length" description="&#x6682;&#x65E0;&#x6587;&#x7AE0;&#xFF0C;&#x4E0D;&#x5982;&#x7A0D;&#x540E;&#x518D;&#x6765;&#x770B;~" />
          <div v-if="total > pageSize" class="home__pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :current-page="page"
              :page-size="pageSize"
              :total="total"
              @current-change="onPageChange"
            />
          </div>
        </template>
      </section>

      <aside class="home__sidebar">
        <SidebarProfile />
        <SidebarNotice />
        <el-skeleton v-if="loadingSidebar && !popularArticles.length" :rows="4" animated />
        <template v-else>
          <SidebarHotList title="&#x70ED;&#x95E8;&#x63A8;&#x8350;" :articles="popularArticles" />
          <SidebarHotList title="&#x6700;&#x65B0;&#x53D1;&#x5E03;" :articles="latestArticles" />
        </template>
        <SidebarTagCloud :tags="metaStore.tags" />
        <SidebarFriendLinks :links="metaStore.friendLinks" />
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import HeroBanner from '@/components/home/HeroBanner.vue';
import TopArticles from '@/components/home/TopArticles.vue';
import ArticleCard from '@/components/article/ArticleCard.vue';
import SidebarProfile from '@/components/sidebar/SidebarProfile.vue';
import SidebarNotice from '@/components/sidebar/SidebarNotice.vue';
import SidebarHotList from '@/components/sidebar/SidebarHotList.vue';
import SidebarTagCloud from '@/components/sidebar/SidebarTagCloud.vue';
import SidebarFriendLinks from '@/components/sidebar/SidebarFriendLinks.vue';
import {
  fetchHomeArticles,
  fetchPopularArticles,
  fetchLatestArticles,
  fetchTopArticles,
} from '@/api/articles';
import type { ArticleListItem } from '@/types';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();
const route = useRoute();

const topArticles = ref<ArticleListItem[]>([]);
const articles = ref<ArticleListItem[]>([]);
const popularArticles = ref<ArticleListItem[]>([]);
const latestArticles = ref<ArticleListItem[]>([]);

const loadingMain = ref(false);
const loadingSidebar = ref(false);

const page = ref(1);
const pageSize = ref(6);
const total = ref(0);

const categoryId = computed(() => {
  const raw = route.query.categoryId || route.query.category;
  return raw ? Number(raw) : undefined;
});
const tagId = computed(() => {
  const raw = route.query.tagId || route.query.tag;
  return raw ? Number(raw) : undefined;
});

const loadTopArticles = async () => {
  const response = await fetchTopArticles(3);
  topArticles.value = (response.data ?? response) as ArticleListItem[];
};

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

const loadArticles = async () => {
  loadingMain.value = true;
  try {
    const response = await fetchHomeArticles({
      page: page.value,
      size: pageSize.value,
      categoryId: categoryId.value,
      tagId: tagId.value,
    });
    const payload = response.data ?? response;
    articles.value = payload.records;
    total.value = payload.total;
  } finally {
    loadingMain.value = false;
  }
};

function onPageChange(next: number) {
  page.value = next;
  loadArticles();
}

onMounted(async () => {
  if (!metaStore.initialized) {
    await metaStore.loadMeta();
  }
  await Promise.all([loadTopArticles(), loadSidebarData(), loadArticles()]);
});

watch(
  () => [categoryId.value, tagId.value],
  () => {
    page.value = 1;
    loadArticles();
  }
);
</script>

<style scoped>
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

.home__pagination {
  display: flex;
  justify-content: center;
  margin: 24px 0;
}

@media (min-width: 1200px) {
  .home__layout {
    grid-template-columns: minmax(0, 2fr) minmax(280px, 1fr);
  }
}
</style>
