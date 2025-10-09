<template>
  <section class="preview">
    <header class="preview__header">
      <div>
        <span class="preview__badge">{{ group.categoryName }}</span>
        <p v-if="group.description" class="preview__desc">{{ group.description }}</p>
      </div>
      <RouterLink :to="{ name: 'categories', query: { id: group.categoryId } }" class="preview__more">
        查看更多
      </RouterLink>
    </header>

    <div class="preview__body" v-if="highlight">
      <article class="preview__highlight" :style="highlightStyle">
        <RouterLink :to="`/article/${highlight.id}`" class="preview__highlight-link">
          <h3>{{ highlight.title }}</h3>
          <p>{{ highlight.summary }}</p>
          <div class="preview__meta">
            <span>{{ highlight.publishTime ? formatDate(highlight.publishTime) : '待发布' }}</span>
            <span>{{ highlight.views }} 阅读 · {{ highlight.likes }} 喜欢</span>
          </div>
        </RouterLink>
      </article>

      <div class="preview__list">
        <RouterLink
          v-for="article in others"
          :key="article.id"
          :to="`/article/${article.id}`"
          class="preview__item"
        >
          <span class="preview__item-title">{{ article.title }}</span>
          <span class="preview__item-meta">{{ article.publishTime ? formatDate(article.publishTime) : '待发布' }}</span>
        </RouterLink>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
// 类 poetize 首页文章速览组件。
import { computed } from 'vue';
import type { ArticleListItem, HomeCategoryGroup } from '@/types';
import { formatDate } from '@/utils/format';

const props = defineProps<{ group: HomeCategoryGroup }>();

const highlight = computed<ArticleListItem | null>(() => props.group.articles[0] ?? null);
const others = computed<ArticleListItem[]>(() => (props.group.articles.length > 1 ? props.group.articles.slice(1) : []));

const highlightStyle = computed(() => {
  if (!highlight.value?.coverImage) return undefined;
  return {
    backgroundImage: `linear-gradient(135deg, rgba(15, 23, 42, 0.75), rgba(15, 23, 42, 0.35)), url(${highlight.value.coverImage})`,
  };
});
</script>

<style scoped>
.preview {
  display: flex;
  flex-direction: column;
  gap: 18px;
  margin-bottom: 28px;
}

.preview__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
}

.preview__badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 999px;
  background: rgba(76, 201, 176, 0.16);
  color: var(--accent-color);
  font-weight: 600;
  letter-spacing: 2px;
}

.preview__desc {
  margin: 10px 0 0;
  color: var(--text-color-secondary);
}

.preview__more {
  color: var(--accent-color);
  font-weight: 600;
  letter-spacing: 1px;
}

.preview__body {
  display: grid;
  gap: 18px;
}

.preview__highlight {
  position: relative;
  border-radius: 28px;
  min-height: 240px;
  background-size: cover;
  background-position: center;
  overflow: hidden;
}

.preview__highlight-link {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 32px;
  color: #fff;
  height: 100%;
}

.preview__highlight-link h3 {
  margin: 0;
  font-size: 1.5rem;
}

.preview__highlight-link p {
  margin: 0;
  line-height: 1.6;
  opacity: 0.85;
}

.preview__meta {
  margin-top: auto;
  display: flex;
  gap: 18px;
  font-size: 0.85rem;
  opacity: 0.8;
}

.preview__list {
  display: grid;
  gap: 12px;
  padding: 18px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 12px 32px rgba(32, 54, 95, 0.12);
}

.preview__item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 16px;
  background: rgba(248, 250, 252, 0.8);
  transition: transform 0.3s ease;
}

.preview__item:hover {
  transform: translateX(6px);
}

.preview__item-title {
  color: var(--text-color-primary);
}

.preview__item-meta {
  color: var(--text-color-secondary);
  font-size: 0.85rem;
}
</style>
