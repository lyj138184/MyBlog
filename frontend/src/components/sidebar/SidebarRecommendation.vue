<template>
  <SidebarPanel class="recommendation-panel">
    <div class="recommendation" :style="coverStyle">
      <div class="recommendation__overlay"></div>
      <div class="recommendation__content">
        <span class="glass-badge">站长推荐</span>
        <h4>{{ recommendation.title }}</h4>
        <p>{{ recommendation.subtitle }}</p>
        <el-button v-if="recommendation.link" type="primary" round size="large" @click="openLink">
          立刻前往
        </el-button>
      </div>
    </div>
  </SidebarPanel>
</template>

<script setup lang="ts">
// 推荐位组件：展示站长自定义的推荐内容。
import { computed } from 'vue';
import SidebarPanel from './SidebarPanel.vue';
import { useMetaStore } from '@/store/meta';

interface RecommendationPayload {
  title: string;
  subtitle: string;
  link?: string;
  cover?: string;
}

const metaStore = useMetaStore();

const recommendation = computed<RecommendationPayload>(() => {
  const fallback: RecommendationPayload = {
    title: metaStore.siteInfo?.webTitle || 'POETIZE 精选',
    subtitle: metaStore.siteInfo?.description || '以诗意记录生活倒影。',
    link: '/about',
    cover: metaStore.siteInfo?.randomCovers?.[0] || metaStore.siteInfo?.backgroundImage,
  };
  const ext = (metaStore.siteInfo?.extra as Record<string, unknown> | undefined)?.recommendation as
    | RecommendationPayload
    | undefined;
  return {
    ...fallback,
    ...(ext ?? {}),
  };
});

const coverStyle = computed(() => ({
  backgroundImage: recommendation.value.cover ? `url(${recommendation.value.cover})` : undefined,
}));

// 打开推荐链接
function openLink() {
  const { link } = recommendation.value;
  if (!link) return;
  if (link.startsWith('http')) {
    window.open(link, '_blank');
  } else {
    window.location.href = link;
  }
}
</script>

<style scoped>
.recommendation-panel {
  padding: 0;
  overflow: hidden;
}

.recommendation {
  position: relative;
  min-height: 260px;
  background-size: cover;
  background-position: center;
  border-radius: var(--border-radius);
}

.recommendation__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(160deg, rgba(15, 23, 42, 0.78), rgba(45, 130, 175, 0.42));
  backdrop-filter: blur(4px);
}

.recommendation__content {
  position: relative;
  z-index: 1;
  padding: 32px 28px 36px;
  color: white;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.recommendation__content h4 {
  margin: 0;
  font-size: 1.4rem;
  letter-spacing: 1px;
}

.recommendation__content p {
  margin: 0;
  font-size: 0.95rem;
  line-height: 1.6;
  color: rgba(243, 245, 247, 0.86);
}
</style>
