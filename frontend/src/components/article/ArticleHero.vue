<template>
  <section class="article-hero card" :style="heroStyle">
    <div class="article-hero__overlay"></div>
    <div class="article-hero__content">
      <div class="article-hero__labels">
        <RouterLink v-if="article.category" :to="{ name: 'categories', query: { id: article.category.id } }">
          {{ article.category.name }}
        </RouterLink>
        <span v-if="article.isTop" class="article-hero__tag">置顶</span>
      </div>
      <h1>{{ article.title }}</h1>
      <p class="article-hero__summary">{{ article.summary }}</p>
      <div class="article-hero__meta">
        <div class="article-hero__author" v-if="article.author">
          <img v-if="article.author.avatar" :src="article.author.avatar" :alt="article.author.nickname" />
          <span>{{ article.author.nickname }}</span>
        </div>
        <span>{{ article.publishTime ? formatDate(article.publishTime) : '待发布' }}</span>
        <span>{{ article.views }} 次阅读 / {{ article.likes }} 次点赞</span>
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
    backgroundImage: `url(${cover})`,
  };
});
</script>

<style scoped>
.article-hero {
  position: relative;
  overflow: hidden;
  padding: 48px;
  margin-bottom: 32px;
  background-size: cover;
  background-position: center;
  color: white;
}

.article-hero__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(140deg, rgba(15, 23, 42, 0.86), rgba(45, 212, 191, 0.32));
}

.article-hero__content {
  position: relative;
  z-index: 1;
  max-width: 780px;
}

.article-hero__labels {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.article-hero__labels a {
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  color: white;
}

.article-hero__tag {
  padding: 4px 10px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  font-size: 0.8rem;
}

.article-hero h1 {
  margin: 0 0 16px;
  font-size: clamp(2rem, 4vw, 2.8rem);
}

.article-hero__summary {
  margin: 0 0 24px;
  font-size: 1.05rem;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
}

.article-hero__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 0.95rem;
  margin-bottom: 18px;
}

.article-hero__author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.article-hero__author img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}

.article-hero__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.article-hero__tags a {
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  font-size: 0.9rem;
  color: white;
}

@media (max-width: 960px) {
  .article-hero {
    padding: 32px 24px;
  }
}
</style>
