<template>
  <article class="article-card card">
    <RouterLink :to="`/article/${article.id}`" class="article-card__cover" v-if="article.coverImage">
      <img :src="article.coverImage" :alt="article.title" loading="lazy" />
    </RouterLink>
    <div class="article-card__content">
      <RouterLink :to="`/article/${article.id}`" class="article-card__title">
        {{ article.title }}
      </RouterLink>
      <p class="article-card__summary">
        {{ article.summary }}
      </p>
      <div class="article-card__meta">
        <div class="article-card__author">
          <img v-if="article.author?.avatar" :src="article.author.avatar" :alt="article.author.nickname" />
          <span>{{ article.author?.nickname || 'Sara' }}</span>
        </div>
        <span>{{ article.publishTime ? formatDate(article.publishTime) : '待发布' }}</span>
        <div class="article-card__stats">
          <el-icon><View /></el-icon>
          <span>{{ article.views }}</span>
          <el-icon><Star /></el-icon>
          <span>{{ article.likes }}</span>
        </div>
      </div>
      <div class="article-card__tags">
        <RouterLink
          v-for="tag in article.tags"
          :key="tag.id"
          :to="{ name: 'tags', query: { id: tag.id } }"
          class="article-card__tag"
        >
          # {{ tag.name }}
        </RouterLink>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
// 列表文章卡片组件。
import { toRefs } from 'vue';
import { View, Star } from '@element-plus/icons-vue';
import type { ArticleListItem } from '@/types';
import { formatDate } from '@/utils/format';

const props = defineProps<{
  article: ArticleListItem;
}>();

const { article } = toRefs(props);
</script>

<style scoped>
.article-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 18px;
  padding: 24px;
  margin-bottom: 24px;
  overflow: hidden;
}

.article-card__cover {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  max-height: 280px;
  display: block;
}

.article-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scale(1);
  transition: transform 0.5s ease;
}

.article-card__cover:hover img {
  transform: scale(1.05);
}

.article-card__title {
  display: block;
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--text-color-primary);
  transition: var(--transition-default);
}

.article-card__title:hover {
  color: var(--accent-color);
}

.article-card__summary {
  margin: 0 0 16px;
  color: var(--text-color-secondary);
  line-height: 1.7;
}

.article-card__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  font-size: 0.9rem;
  color: var(--text-color-secondary);
}

.article-card__author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.article-card__author img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.article-card__stats {
  display: flex;
  align-items: center;
  gap: 8px;
}

.article-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
}

.article-card__tag {
  padding: 6px 12px;
  background: rgba(76, 201, 176, 0.12);
  color: var(--accent-color);
  border-radius: 999px;
  font-size: 0.85rem;
  transition: var(--transition-default);
}

.article-card__tag:hover {
  background: rgba(76, 201, 176, 0.2);
}

@media (min-width: 880px) {
  .article-card {
    grid-template-columns: 280px minmax(0, 1fr);
    align-items: center;
  }
}
</style>
