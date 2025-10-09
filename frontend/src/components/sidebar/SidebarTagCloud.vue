<template>
  <SidebarPanel title="&#x70ED;&#x95E8;&#x6807;&#x7B7E;">
    <div class="tag-cloud">
      <RouterLink
        v-for="tag in tags"
        :key="tag.id"
        :to="{ name: 'tags', query: { id: tag.id } }"
        class="tag-cloud__item"
        :style="getTagStyle(tag)"
      >
        # {{ tag.name }}
      </RouterLink>
      <span v-if="!tags.length" class="tag-cloud__empty">&#x6682;&#x65E0;&#x6807;&#x7B7E;</span>
    </div>
  </SidebarPanel>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { Tag } from '@/types';
import SidebarPanel from './SidebarPanel.vue';

const props = defineProps<{
  tags: Tag[];
}>();

const tags = computed(() => props.tags);

function getTagStyle(tag: Tag) {
  const base = (tag.id % 5) / 5;
  const opacity = 0.5 + base;
  return {
    background: `rgba(76, 201, 176, ${opacity})`,
  };
}
</script>

<style scoped>
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-cloud__item {
  padding: 6px 14px;
  border-radius: 999px;
  color: white;
  font-size: 0.85rem;
  transition: var(--transition-default);
  box-shadow: 0 8px 18px rgba(76, 201, 176, 0.24);
}

.tag-cloud__item:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 32px rgba(76, 201, 176, 0.28);
}

.tag-cloud__empty {
  color: rgba(95, 108, 123, 0.6);
}
</style>
