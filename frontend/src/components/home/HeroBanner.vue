<template>
  <section class="hero card" :style="bannerStyle">
    <div class="hero__overlay"></div>
    <div class="hero__waves hero__waves--back"></div>
    <div class="hero__waves hero__waves--front"></div>
    <div class="hero__content">
      <h2>{{ siteTitle }}</h2>
      <p class="hero__subtitle">{{ siteSubtitle }}</p>
      <p class="hero__description">{{ siteDescription }}</p>
      <div v-if="notices.length" class="hero__notices">
        <span class="hero__pill">站点公告</span>
        <ul>
          <li v-for="notice in notices" :key="notice">
            <el-icon><Bell /></el-icon>
            <span>{{ notice }}</span>
          </li>
        </ul>
      </div>
    </div>
    <img v-if="avatarUrl" :src="avatarUrl" alt="site avatar" class="hero__avatar" />
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { Bell } from '@element-plus/icons-vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

const siteTitle = computed(() => metaStore.siteInfo?.webTitle || metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '诗意在路上');
const siteDescription = computed(
  () => metaStore.siteInfo?.description || 'Sara 的个人博客，记录影像、诗与远方。'
);
const avatarUrl = computed(() => metaStore.siteInfo?.avatarUrl);
const notices = computed(() => metaStore.notices);
const bannerStyle = computed(() => {
  if (!metaStore.heroBackground) return undefined;
  return {
    backgroundImage: `url(${metaStore.heroBackground})`,
  };
});
</script>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  min-height: 280px;
  padding: 48px;
  display: flex;
  align-items: center;
  gap: 36px;
  background-size: cover;
  background-position: center;
  color: white;
  margin-bottom: 36px;
}

.hero__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.82), rgba(45, 130, 175, 0.6));
}

.hero__waves {
  position: absolute;
  left: 0;
  right: 0;
  height: 90px;
  pointer-events: none;
  background-repeat: repeat-x;
  opacity: 0.45;
}

.hero__waves--back {
  bottom: -10px;
  background-image: radial-gradient(circle at 50% 50%, rgba(255, 255, 255, 0.45) 0, rgba(255, 255, 255, 0) 60%);
  filter: blur(16px);
}

.hero__waves--front {
  bottom: -28px;
  height: 120px;
  background-image: linear-gradient(90deg, rgba(255, 255, 255, 0.6) 0%, rgba(255, 255, 255, 0) 60%);
}

.hero__content {
  position: relative;
  max-width: 620px;
  z-index: 1;
}

.hero h2 {
  margin: 0 0 16px;
  font-size: 2.4rem;
  letter-spacing: 2px;
}

.hero__subtitle {
  margin: 0 0 18px;
  font-size: 1.2rem;
  font-weight: 500;
}

.hero__description {
  margin: 0 0 24px;
  line-height: 1.8;
}

.hero__notices {
  background: rgba(255, 255, 255, 0.12);
  border-radius: 16px;
  padding: 16px 20px;
  backdrop-filter: blur(12px);
}

.hero__pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  margin-bottom: 10px;
  font-size: 0.85rem;
}

.hero__notices ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hero__notices li {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.95rem;
}

.hero__avatar {
  position: relative;
  width: clamp(120px, 22vw, 180px);
  height: clamp(120px, 22vw, 180px);
  border-radius: 32px;
  box-shadow: 0 32px 56px rgba(0, 0, 0, 0.25);
  object-fit: cover;
  z-index: 1;
  border: 4px solid rgba(255, 255, 255, 0.5);
}

@media (max-width: 960px) {
  .hero {
    flex-direction: column;
    text-align: center;
    padding: 32px 24px;
  }

  .hero__content {
    max-width: none;
  }

  .hero__avatar {
    margin-top: 16px;
  }
}
</style>
