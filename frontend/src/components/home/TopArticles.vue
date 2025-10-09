<template>
  <div class="top-articles card" v-if="articles.length">
    <div
      class="top-articles__item"
      v-for="article in articles"
      :key="article.id"
      :style="{ backgroundImage: article.coverImage ? `url(${article.coverImage})` : undefined }"
    >
      <div class="top-articles__overlay"></div>
      <div class="top-articles__content">
        <RouterLink :to="`/article/${article.id}`">
          <h3>{{ article.title }}</h3>
        </RouterLink>
        <p>{{ article.summary }}</p>
        <div class="top-articles__meta">
          <span>{{ article.publishTime ? formatDate(article.publishTime) : '&#x5C1A;&#x672A;&#x53D1;&#x5E03;' }}</span>
          <span>{{ article.views }} &#x6B21;&#x9605;&#x8BFB; / {{ article.likes }} &#x6B21;&#x70B9;&#x8D5E;</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ArticleListItem } from '@/types';
import { formatDate } from '@/utils/format';

defineProps<{
  articles: ArticleListItem[];
}>();
</script>

<style scoped>
.top-articles {
  display: grid;
  gap: 18px;
  padding: 24px;
  margin-bottom: 28px;
}

.top-articles__item {
  position: relative;
  border-radius: 18px;
  overflow: hidden;
  min-height: 210px;
  display: flex;
  align-items: flex-end;
  background-size: cover;
  background-position: center;
}

.top-articles__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, rgba(30, 41, 59, 0.85), rgba(45, 212, 191, 0.3));
}

.top-articles__content {
  position: relative;
  padding: 28px;
  color: white;
  z-index: 1;
}

.top-articles__content h3 {
  margin: 0 0 12px;
  font-size: 1.4rem;
}

.top-articles__content p {
  margin: 0 0 12px;
  font-size: 0.95rem;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.82);
}

.top-articles__meta {
  display: flex;
  gap: 16px;
  font-size: 0.8rem;
  opacity: 0.85;
}

@media (min-width: 960px) {
  .top-articles {
    grid-template-columns: repeat(3, 1fr);
  }

  .top-articles__item:first-child {
    grid-column: span 3;
    min-height: 300px;
  }
}
</style>
