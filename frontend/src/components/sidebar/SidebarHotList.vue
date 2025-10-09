<template>
  <SidebarPanel :title="title">
    <ul class="hot-list">
      <li v-for="(item, index) in articles" :key="item.id">
        <span class="hot-list__index">{{ index + 1 }}</span>
        <div>
          <RouterLink :to="`/article/${item.id}`" class="hot-list__title">
            {{ item.title }}
          </RouterLink>
          <p class="hot-list__meta">{{ item.views }} &#x6B21;&#x9605;&#x8BFB; / {{ item.likes }} &#x6B21;&#x559C;&#x6B22;</p>
        </div>
      </li>
      <li v-if="!articles.length" class="hot-list__empty">&#x6682;&#x65E0;&#x6570;&#x636E;</li>
    </ul>
  </SidebarPanel>
</template>

<script setup lang="ts">
import SidebarPanel from './SidebarPanel.vue';
import type { ArticleListItem } from '@/types';

defineProps<{
  title: string;
  articles: ArticleListItem[];
}>();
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
  grid-template-columns: 32px 1fr;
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
