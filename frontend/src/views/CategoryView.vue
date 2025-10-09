<template>
  <div class="taxonomy container">
    <header class="taxonomy__header">
      <h1>&#x5206;&#x7C7B;&#x5BFC;&#x822A;</h1>
      <p>&#x6309;&#x4E3B;&#x9898;&#x53BB;&#x53D1;&#x73B0;&#x66F4;&#x591A;&#x611F;&#x5174;&#x8DA3;&#x7684;&#x5185;&#x5BB9;&#x3002;</p>
    </header>
    <div class="taxonomy__grid">
      <RouterLink
        v-for="category in categories"
        :key="category.id"
        :to="{ name: 'home', query: { categoryId: category.id } }"
        class="taxonomy__item card"
      >
        <h3>{{ category.name }}</h3>
        <p>{{ category.description || '&#x6682;&#x65E0;&#x63CF;&#x8FF0;' }}</p>
      </RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

onMounted(() => {
  metaStore.loadMeta().catch(() => undefined);
});

const categories = computed(() => metaStore.categories);
</script>

<style scoped>
.taxonomy__header {
  margin: 48px 0 24px;
  text-align: center;
}

.taxonomy__grid {
  display: grid;
  gap: 24px;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.taxonomy__item {
  padding: 24px;
  text-align: left;
  transition: var(--transition-default);
}

.taxonomy__item:hover {
  transform: translateY(-4px);
}

.taxonomy__item h3 {
  margin: 0 0 12px;
}

.taxonomy__item p {
  margin: 0;
  color: var(--text-color-secondary);
  line-height: 1.6;
}
</style>
