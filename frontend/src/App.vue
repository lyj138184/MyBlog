<template>
  <div class="app-shell">
    <AppHeader />
    <main class="app-content">
      <router-view />
    </main>
    <AppFooter />
    <FloatingActions />
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue';
import AppHeader from '@/components/layout/AppHeader.vue';
import AppFooter from '@/components/layout/AppFooter.vue';
import FloatingActions from '@/components/common/FloatingActions.vue';
import { useMetaStore } from '@/store/meta';
import { useUiStore } from '@/store/ui';

const metaStore = useMetaStore();
const uiStore = useUiStore();

// 监听页面滚动更新导航栏状态
let lastScrollTop = 0;

const handleScroll = () => {
  const scrollTop = window.scrollY;
  const solid = scrollTop > window.innerHeight / 2;
  const visible = scrollTop < 120 || scrollTop < lastScrollTop;
  lastScrollTop = scrollTop;
  uiStore.updateToolbar(visible, solid);
};

onMounted(() => {
  // Preload global metadata (site info, categories, tags) before rendering pages.
  metaStore.loadMeta().catch((error) => {
    console.error('Failed to bootstrap site meta', error);
  });
  window.addEventListener('scroll', handleScroll, { passive: true });
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>

<style scoped>
.app-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: transparent;
}

.app-content {
  flex: 1 1 auto;
  padding: 120px 0 80px;
}
</style>
