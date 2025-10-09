<template>
  <div class="about container">
    <section class="about__hero card">
      <h1>{{ siteTitle }}</h1>
      <p>{{ siteSubtitle }}</p>
    </section>
    <section class="about__content card">
      <h2>关于本站</h2>
      <p>{{ siteDescription }}</p>
      <div v-if="extra">
        <h3>站点档案</h3>
        <pre>{{ extra }}</pre>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

onMounted(() => {
  metaStore.loadMeta().catch(() => undefined);
});

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '诗与远方都在这里');
const siteDescription = computed(() => metaStore.siteInfo?.description || '记录文字、影像与灵感的个人空间。');
const extra = computed(() => {
  if (!metaStore.siteInfo?.extra) return null;
  try {
    return JSON.stringify(metaStore.siteInfo.extra, null, 2);
  } catch (e) {
    return null;
  }
});
</script>

<style scoped>
.about {
  display: flex;
  flex-direction: column;
  gap: 28px;
  margin-top: 48px;
}

.about__hero {
  padding: 36px;
  text-align: center;
  background: linear-gradient(135deg, rgba(76, 201, 176, 0.18), rgba(33, 150, 243, 0.12));
}

.about__content {
  padding: 32px;
  line-height: 1.8;
}

.about__content pre {
  background: rgba(15, 23, 42, 0.9);
  color: #f1f5f9;
  border-radius: 12px;
  padding: 18px;
  overflow-x: auto;
}
</style>
