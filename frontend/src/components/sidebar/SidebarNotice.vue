<template>
  <SidebarPanel title="&#x6700;&#x65B0;&#x516C;&#x544A;">
    <ul class="notice-list">
      <li v-for="notice in notices" :key="notice">
        <el-icon><Notification /></el-icon>
        <span>{{ notice }}</span>
      </li>
      <li v-if="!notices.length" class="notice-list__empty">&#x6682;&#x65E0;&#x516C;&#x544A;&#x4FE1;&#x606F;</li>
    </ul>
  </SidebarPanel>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { Notification } from '@element-plus/icons-vue';
import SidebarPanel from './SidebarPanel.vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();
const notices = computed(() => metaStore.notices);
</script>

<style scoped>
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin: 0;
  padding: 0;
  list-style: none;
  color: var(--text-color-secondary);
}

.notice-list li {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notice-list__empty {
  justify-content: center;
  color: rgba(95, 108, 123, 0.6);
}
</style>
