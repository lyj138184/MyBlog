<template>
  <SidebarPanel :title="title">
    <ul class="hot-list">
      <li v-for="(item, index) in articles" :key="item.id">
        <span class="hot-list__index">{{ index + 1 }}</span>
        <RouterLink :to="`/article/${item.id}`" class="hot-list__thumb">
          <img :src="item.coverImage || fallbackCover" :alt="item.title" loading="lazy" />
        </RouterLink>
        <div>
          <RouterLink :to="`/article/${item.id}`" class="hot-list__title">
            {{ item.title }}
          </RouterLink>
          <p class="hot-list__meta">{{ item.views }} 次阅读 / {{ item.likes }} 次喜欢</p>
        </div>
      </li>
      <li v-if="!articles.length" class="hot-list__empty">暂无数据</li>
    </ul>
  </SidebarPanel>
</template>

<script setup lang="ts">
import SidebarPanel from './SidebarPanel.vue';
import type { ArticleListItem } from '@/types';
import { computed } from 'vue';
import { useMetaStore } from '@/store/meta';

defineProps<{
  title: string;
  articles: ArticleListItem[];
}>();
const metaStore = useMetaStore();
const fallbackCover = computed(
  () =>
    metaStore.siteInfo?.randomCovers?.[1] ||
    metaStore.heroBackground ||
    'https://file.poetize.cn/assets/cover-hello-poetize.jpg'
);
</script>

<style scoped>
.hot-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.hot-list li {
  display: grid;
  grid-template-columns: 32px 72px 1fr;
  align-items: center;
  gap: 12px;
}

.hot-list__index {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: rgba(76, 201, 176, 0.12);
  color: var(--accent-color);
  font-weight: 600;
}

.hot-list__thumb {
  position: relative;
  display: block;
  width: 72px;
  height: 56px;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 12px 24px rgba(45, 100, 165, 0.18);
  transition: transform 0.3s ease;
}

.hot-list__thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hot-list__thumb:hover {
  transform: translateY(-3px);
}

.hot-list__title {
  color: var(--text-color-primary);
  transition: var(--transition-default);
  font-size: 0.95rem;
  line-height: 1.4;
}

.hot-list__title:hover {
  color: var(--accent-color);
}

.hot-list__meta {
  margin: 4px 0 0;
  font-size: 0.75rem;
  color: var(--text-color-secondary);
}

.hot-list__empty {
  grid-column: 1 / -1;
  justify-content: center;
  color: rgba(95, 108, 123, 0.6);
}
</style>
