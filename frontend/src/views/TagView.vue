<template>
  <div class="taxonomy container">
    <header class="taxonomy__header">
      <h1>&#x6807;&#x7B7E;&#x4E91;</h1>
      <p>&#x70B9;&#x51FB;&#x4E00;&#x4E2A;&#x6807;&#x7B7E;&#xFF0C;&#x524D;&#x5F80;&#x76F8;&#x5173;&#x5185;&#x5BB9;&#x4E4B;&#x65C5;&#x3002;</p>
    </header>
    <div class="tag-cloud">
      <RouterLink
        v-for="tag in tags"
        :key="tag.id"
        :to="{ name: 'home', query: { tagId: tag.id } }"
        :style="getTagStyle(tag)"
      >
        # {{ tag.name }}
      </RouterLink>
      <span v-if="!tags.length" class="tag-cloud__empty">&#x6682;&#x65E0;&#x6807;&#x7B7E;&#x6570;&#x636E;</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import type { Tag } from '@/types';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

onMounted(() => {
  metaStore.loadMeta().catch(() => undefined);
});

const tags = computed(() => metaStore.tags);

function getTagStyle(tag: Tag) {
  const hue = (tag.id * 37) % 360;
  return {
    background: `linear-gradient(135deg, hsla(${hue}, 70%, 55%, 0.75), hsla(${(hue + 40) % 360}, 70%, 55%, 0.85))`,
  };
}
</script>

<style scoped>
.taxonomy__header {
  margin: 48px 0 24px;
  text-align: center;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
}

.tag-cloud a {
  padding: 8px 18px;
  border-radius: 999px;
  color: white;
  font-weight: 600;
  box-shadow: 0 16px 32px rgba(52, 84, 108, 0.2);
  transition: var(--transition-default);
}

.tag-cloud a:hover {
  transform: translateY(-4px);
}

.tag-cloud__empty {
  color: rgba(95, 108, 123, 0.6);
}
</style>
