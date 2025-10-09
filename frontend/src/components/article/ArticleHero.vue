<template>
  <section class="article-hero" :style="heroStyle">
    <div class="article-hero__mask"></div>
    <div class="article-hero__content container">
      <div class="article-hero__breadcrumb">
        <RouterLink to="/">首页</RouterLink>
        <span>·</span>
        <RouterLink v-if="article.category" :to="{ name: 'categories', query: { id: article.category.id } }">
          {{ article.category.name }}
        </RouterLink>
        <span v-else>未分类</span>
      </div>
      <h1>{{ article.title }}</h1>
      <p v-if="article.summary" class="article-hero__summary">{{ article.summary }}</p>
      <div class="article-hero__meta">
        <div class="article-hero__author" v-if="article.author">
          <img v-if="article.author.avatar" :src="article.author.avatar" :alt="article.author.nickname" />
          <div>
            <span class="article-hero__author-name">{{ article.author.nickname }}</span>
            <time>{{ article.publishTime ? formatDate(article.publishTime) : '待发布' }}</time>
          </div>
        </div>
        <div class="article-hero__stat">
          <strong>{{ article.views }}</strong>
          <span>阅读</span>
        </div>
        <div class="article-hero__stat">
          <strong>{{ article.likes }}</strong>
          <span>喜欢</span>
        </div>
        <span v-if="article.isTop" class="article-hero__badge">置顶精选</span>
      </div>
      <div class="article-hero__tags" v-if="article.tags?.length">
        <RouterLink v-for="tag in article.tags" :key="tag.id" :to="{ name: 'tags', query: { id: tag.id } }">
          # {{ tag.name }}
        </RouterLink>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, toRefs } from 'vue';
import type { ArticleDetail } from '@/types';
import { formatDate } from '@/utils/format';

const props = defineProps<{
  article: ArticleDetail;
}>();

const { article } = toRefs(props);

const heroStyle = computed(() => {
  const cover = article.value?.coverImage;
  if (!cover) return undefined;
  return {
    backgroundImage: `linear-gradient(140deg, rgba(15, 23, 42, 0.72), rgba(15, 23, 42, 0.35)), url(${cover})`,
  };
});
</script>

<style scoped>
.article-hero {
  position: relative;
  min-height: 360px;
  color: #fff;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: flex-end;
}

.article-hero__mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.92), rgba(15, 23, 42, 0.2));
}

.article-hero__content {
  position: relative;
  z-index: 1;
  padding: 72px 0 56px;
  max-width: 880px;
}

.article-hero__breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.9rem;
  margin-bottom: 18px;
  opacity: 0.8;
}

.article-hero__breadcrumb a {
  color: inherit;
}

.article-hero__summary {
  margin: 12px 0 24px;
  font-size: 1.1rem;
  line-height: 1.8;
  opacity: 0.85;
}

.article-hero__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  align-items: center;
}

.article-hero__author {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-right: 24px;
  border-right: 1px solid rgba(255, 255, 255, 0.25);
}

.article-hero__author img {
  width: 52px;
  height: 52px;
  border-radius: 18px;
  object-fit: cover;
  box-shadow: 0 18px 28px rgba(0, 0, 0, 0.25);
}

.article-hero__author-name {
  display: block;
  font-weight: 600;
  font-size: 1rem;
}

.article-hero__author time {
  font-size: 0.85rem;
  opacity: 0.75;
}

.article-hero__stat {
  display: flex;
  flex-direction: column;
  text-align: center;
}

.article-hero__stat strong {
  font-size: 1.4rem;
}

.article-hero__stat span {
  font-size: 0.8rem;
  opacity: 0.8;
}

.article-hero__badge {
  padding: 6px 16px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  font-size: 0.85rem;
  letter-spacing: 2px;
}

.article-hero__tags {
  margin-top: 28px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.article-hero__tags a {
  padding: 6px 18px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.28);
  color: inherit;
  font-size: 0.9rem;
}

@media (max-width: 960px) {
  .article-hero__content {
    padding: 64px 0 48px;
  }
  .article-hero__author {
    border: none;
    padding-right: 0;
  }
}
</style>
