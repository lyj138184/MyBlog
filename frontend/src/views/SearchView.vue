<template>
  <div class="search container">
    <header class="search__header">
      <h1>&#x7AD9;&#x5185;&#x641C;&#x7D22;</h1>
      <p>&#x8F93;&#x5165;&#x5173;&#x952E;&#x5B57;&#x5373;&#x53EF;&#x5B9A;&#x4F4D;&#x4F60;&#x611F;&#x5174;&#x8DA3;&#x7684;&#x6587;&#x7AE0;&#x3002;</p>
    </header>

    <div class="search__bar">
      <el-input
        v-model="keyword"
        size="large"
        clearable
        placeholder="&#x8F93;&#x5165;&#x5173;&#x952E;&#x8BCD;&#x540E;&#x6309;&#x56DE;&#x8F66;"
        @keyup.enter="onSearch"
        @clear="onClear"
      >
        <template #suffix>
          <el-icon class="search__icon" @click="onSearch"><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <section v-if="hasSearched" class="search__results" v-loading="loading">
      <el-empty v-if="!articles.length" description="&#x672A;&#x627E;&#x5230;&#x76F8;&#x5173;&#x5185;&#x5BB9;&#xFF0C;&#x8BF7;&#x5C1D;&#x8BD5;&#x5176;&#x4ED6;&#x5173;&#x952E;&#x8BCD;&#x3002;" />
      <template v-else>
        <p class="search__hint">&#x5171;&#x627E;&#x5230; {{ total }} &#x7BC7;&#x76F8;&#x5173;&#x6587;&#x7AE0;&#xFF1A;</p>
        <div class="search__list">
          <ArticleCard v-for="item in articles" :key="item.id" :article="item" />
        </div>
        <div v-if="total > pageSize" class="search__pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="page"
            :page-size="pageSize"
            :total="total"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </section>

    <el-empty
      v-else
      description="&#x5F00;&#x59CB;&#x641C;&#x7D22;&#x524D;&#xFF0C;&#x53EF;&#x4EE5;&#x8F93;&#x5165;&#x5173;&#x952E;&#x8BCD;&#x5E76;&#x6309;&#x56DE;&#x8F66;&#x952E;&#x3002;"
    />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Search } from '@element-plus/icons-vue';
import ArticleCard from '@/components/article/ArticleCard.vue';
import { fetchSearchArticles } from '@/api/articles';
import type { ArticleListItem, PageResult } from '@/types';

const route = useRoute();
const router = useRouter();

const keyword = ref<string>(typeof route.query.q === 'string' ? route.query.q : '');
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);
const loading = ref(false);
const articles = ref<ArticleListItem[]>([]);
const hasSearched = ref(false);

const trimmedKeyword = computed(() => keyword.value.trim());

type SearchResponse = PageResult<ArticleListItem> | { data: PageResult<ArticleListItem> };

async function loadResults() {
  if (!trimmedKeyword.value) {
    articles.value = [];
    total.value = 0;
    hasSearched.value = false;
    return;
  }

  loading.value = true;
  try {
    const response = (await fetchSearchArticles({
      keyword: trimmedKeyword.value,
      page: page.value,
      size: pageSize.value,
    })) as SearchResponse;
    const payload = 'data' in response ? response.data : response;
    articles.value = payload.records;
    total.value = payload.total;
    hasSearched.value = true;
  } catch (error) {
    articles.value = [];
    total.value = 0;
    hasSearched.value = true;
  } finally {
    loading.value = false;
  }
}

function syncRouteQuery() {
  if (trimmedKeyword.value) {
    router.replace({ name: 'search', query: { q: trimmedKeyword.value, page: page.value.toString() } });
  } else {
    router.replace({ name: 'search' });
  }
}

function onSearch() {
  if (!trimmedKeyword.value) {
    articles.value = [];
    total.value = 0;
    hasSearched.value = false;
    syncRouteQuery();
    return;
  }
  page.value = 1;
  syncRouteQuery();
  loadResults();
}

function onClear() {
  keyword.value = '';
  page.value = 1;
  articles.value = [];
  total.value = 0;
  hasSearched.value = false;
  syncRouteQuery();
}

function handlePageChange(nextPage: number) {
  if (nextPage === page.value) {
    return;
  }
  page.value = nextPage;
  syncRouteQuery();
  loadResults();
}

watch(
  () => route.query.q,
  (next) => {
    const nextKeyword = typeof next === 'string' ? next : '';
    if (nextKeyword !== keyword.value) {
      keyword.value = nextKeyword;
      page.value = 1;
      loadResults();
    }
  }
);

watch(
  () => route.query.page,
  (next) => {
    const nextPage = Number(next);
    if (!Number.isNaN(nextPage) && nextPage > 0 && nextPage !== page.value) {
      page.value = nextPage;
      loadResults();
    }
  }
);

onMounted(() => {
  const initialPage = Number(route.query.page);
  if (!Number.isNaN(initialPage) && initialPage > 0) {
    page.value = initialPage;
  }
  if (trimmedKeyword.value) {
    loadResults();
  }
});
</script>

<style scoped>
.search {
  margin: 48px auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 780px;
}

.search__header {
  text-align: center;
}

.search__bar {
  display: flex;
  gap: 12px;
}

.search__icon {
  cursor: pointer;
}

.search__results {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.search__hint {
  margin: 0;
  color: var(--text-color-secondary);
}

.search__list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search__pagination {
  display: flex;
  justify-content: center;
}
</style>
