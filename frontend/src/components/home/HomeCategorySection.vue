<template>
  <section class="category-section glass-panel">
    <header class="category-section__header">
      <div>
        <span class="glass-badge">{{ group.categoryName }}</span>
        <p v-if="group.description" class="category-section__desc">{{ group.description }}</p>
      </div>
      <RouterLink :to="{ name: 'categories', query: { id: group.categoryId } }" class="category-section__more">MORE</RouterLink>
    </header>

    <div class="category-section__grid">
      <article v-for="article in group.articles" :key="article.id" class="category-card">
        <RouterLink :to="`/article/${article.id}`" class="category-card__cover">
          <img :src="article.coverImage || fallbackCover" :alt="article.title" loading="lazy" />
          <div class="category-card__overlay"></div>
        </RouterLink>
        <div class="category-card__content">
          <RouterLink :to="`/article/${article.id}`" class="category-card__title">{{ article.title }}</RouterLink>
          <p class="category-card__summary">{{ article.summary }}</p>
          <div class="category-card__meta">
            <span>{{ article.publishTime ? formatDate(article.publishTime) : '草稿箱' }}</span>
            <span>{{ article.views }} 次阅读</span>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
// 首页分类区块组件，展示某个分类下的精选文章。
import { computed } from 'vue';
import { useMetaStore } from '@/store/meta';
import { formatDate } from '@/utils/format';
import type { HomeCategoryGroup } from '@/types';

defineProps<{
  group: HomeCategoryGroup;
}>();

const metaStore = useMetaStore();

const fallbackCover = computed(
  () =>
    metaStore.siteInfo?.randomCovers?.[2] ||
    metaStore.siteInfo?.backgroundImage ||
    'https://file.poetize.cn/assets/random-cover-2.jpg'
);

</script>

<style scoped>
.category-section {
  padding: 28px;
  border-radius: 28px;
  margin-bottom: 36px;
}

.category-section__header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
}

.category-section__desc {
  margin: 12px 0 0;
  color: var(--text-color-secondary);
  font-size: 0.9rem;
}

.category-section__more {
  font-weight: 600;
  letter-spacing: 4px;
  color: var(--accent-color);
  transition: var(--transition-default);
}

.category-section__more:hover {
  transform: translateX(4px);
}

.category-section__grid {
  display: grid;
  gap: 22px;
}

@media (min-width: 960px) {
  .category-section__grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.category-card {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  overflow: hidden;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.75);
  border: 1px solid rgba(255, 255, 255, 0.4);
  box-shadow: var(--glass-shadow-soft);
}

@media (min-width: 700px) {
  .category-card {
    grid-template-columns: 260px 1fr;
  }
}

.category-card__cover {
  position: relative;
  display: block;
  min-height: 180px;
}

.category-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-card__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, rgba(45, 130, 175, 0.45), rgba(76, 201, 176, 0.25));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.category-card:hover .category-card__overlay {
  opacity: 1;
}

.category-card__content {
  padding: 22px 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-card__title {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--text-color-primary);
  transition: var(--transition-default);
}

.category-card__title:hover {
  color: var(--accent-color);
}

.category-card__summary {
  margin: 0;
  font-size: 0.9rem;
  color: var(--text-color-secondary);
  line-height: 1.6;
  max-height: 3.6em;
  overflow: hidden;
}

.category-card__meta {
  display: flex;
  gap: 16px;
  font-size: 0.8rem;
  color: var(--text-color-secondary);
  margin-top: auto;
}
</style>
