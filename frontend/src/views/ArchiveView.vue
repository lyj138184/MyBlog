<template>
  <div class="archive container">
    <header class="archive__header">
      <h1>归档展示</h1>
      <p>沿着时间线回顾每一个灵感与瞬间</p>
    </header>
    <el-skeleton v-if="loading" :rows="6" animated />
    <el-empty v-else-if="!archives.length" description="暂时没有归档记录" />
    <el-timeline v-else class="archive__timeline">
      <el-timeline-item
        v-for="group in archives"
        :key="group.month"
        :timestamp="group.month"
        placement="top"
      >
        <div class="archive__month card">
          <RouterLink v-for="item in group.articles" :key="item.id" :to="`/article/${item.id}`">
            <h3>{{ item.title }}</h3>
            <p>{{ formatDate(item.publishTime, 'YYYY-MM-DD') }}</p>
          </RouterLink>
        </div>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { fetchArchives } from '@/api/articles';
import type { ArticleArchive } from '@/types';
import { formatDate } from '@/utils/format';

const archives = ref<ArticleArchive[]>([]);
const loading = ref(false);

onMounted(async () => {
  loading.value = true;
  try {
    const response = await fetchArchives();
    archives.value = (response.data ?? response) as ArticleArchive[];
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.archive__header {
  margin: 48px 0 32px;
  text-align: center;
}

.archive__timeline {
  --el-timeline-node-size: 14px;
}

.archive__month {
  padding: 18px 24px;
  display: grid;
  gap: 16px;
}

.archive__month a {
  display: block;
  padding: 12px 0;
  border-bottom: 1px dashed rgba(76, 201, 176, 0.2);
  transition: var(--transition-default);
}

.archive__month a:last-child {
  border-bottom: none;
}

.archive__month a:hover {
  color: var(--accent-color);
}

.archive__month h3 {
  margin: 0 0 6px;
}

.archive__month p {
  margin: 0;
  color: var(--text-color-secondary);
  font-size: 0.85rem;
}
</style>
