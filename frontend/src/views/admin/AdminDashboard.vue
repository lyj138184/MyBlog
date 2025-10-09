<template>
  <div class="admin-dashboard">
    <el-card v-for="stat in stats" :key="stat.label" class="admin-dashboard__card">
      <span class="admin-dashboard__value">{{ stat.value }}</span>
      <span class="admin-dashboard__label">{{ stat.label }}</span>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

const stats = computed(() => [
  { label: '\u6587\u7AE0\u603B\u6570', value: metaStore.siteSummary?.totalArticles ?? 0 },
  { label: '\u603B\u6D4F\u89C8\u91CF', value: metaStore.siteSummary?.totalViews ?? 0 },
  { label: '\u8BC4\u8BBA\u603B\u6570', value: metaStore.siteSummary?.totalComments ?? 0 },
  { label: '\u5F53\u65E5 PV', value: metaStore.siteSummary?.todayPv ?? 0 },
  { label: '\u5F53\u65E5 UV', value: metaStore.siteSummary?.todayUv ?? 0 },
]);
</script>

<style scoped>
.admin-dashboard {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 18px;
}

.admin-dashboard__card {
  text-align: center;
  padding: 24px 12px;
}

.admin-dashboard__value {
  display: block;
  font-size: 2rem;
  font-weight: 700;
  color: var(--accent-color);
}

.admin-dashboard__label {
  color: var(--text-color-secondary);
}
</style>
