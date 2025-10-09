<template>
  <div class="app-shell">
    <AppHeader />
    <main class="app-content">
      <router-view />
    </main>
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import AppHeader from '@/components/layout/AppHeader.vue';
import AppFooter from '@/components/layout/AppFooter.vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

onMounted(() => {
  // Preload global metadata (site info, categories, tags) before rendering pages.
  metaStore.loadMeta().catch((error) => {
    console.error('Failed to bootstrap site meta', error);
  });
});
</script>

<style scoped>
.app-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.86) 0%, rgba(243, 245, 247, 0.95) 100%);
}

.app-content {
  flex: 1;
  padding: 24px 0 64px;
}
</style>
