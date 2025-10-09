<template>
  <section class="stats" v-if="summary">
    <div v-for="item in stats" :key="item.label" class="stats__item">
      <span class="stats__value">{{ item.value }}</span>
      <span class="stats__label">{{ item.label }}</span>
    </div>
  </section>
</template>

<script setup lang="ts">
// 首页数据条：展示文章、浏览量等核心统计。
import { computed } from 'vue';
import type { SiteSummary } from '@/types';

const props = defineProps<{ summary: SiteSummary | null }>();

const stats = computed(() => {
  if (!props.summary) return [];
  const { totalArticles, totalViews, totalCategories, totalTags, totalComments } = props.summary;
  return [
    { label: '文章', value: totalArticles },
    { label: '访问', value: totalViews },
    { label: '分类', value: totalCategories },
    { label: '标签', value: totalTags },
    { label: '评论', value: totalComments },
  ];
});
</script>

<style scoped>
.stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 18px;
  padding: 22px 24px;
  border-radius: 26px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(240, 248, 255, 0.75));
  box-shadow: 0 16px 32px rgba(32, 54, 95, 0.12);
  backdrop-filter: blur(18px);
}

.stats__item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stats__value {
  font-size: 1.6rem;
  font-weight: 700;
  color: var(--accent-color);
}

.stats__label {
  font-size: 0.9rem;
  color: var(--text-color-secondary);
}
</style>
