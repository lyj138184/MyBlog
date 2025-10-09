<template>
  <SidebarPanel>
    <div class="profile">
      <img v-if="avatarUrl" :src="avatarUrl" :alt="siteTitle" class="profile__avatar" />
      <h4>{{ siteTitle }}</h4>
      <p class="profile__slogan">{{ siteSubtitle }}</p>
      <p class="profile__desc">{{ siteDescription }}</p>
      <div class="profile__stats">
        <div>
          <strong>{{ siteSummary?.totalArticles ?? 0 }}</strong>
          <span>&#x6587;&#x7AE0;</span>
        </div>
        <div>
          <strong>{{ siteSummary?.totalViews ?? 0 }}</strong>
          <span>&#x6D4F;&#x89C8;</span>
        </div>
        <div>
          <strong>{{ siteSummary?.totalComments ?? 0 }}</strong>
          <span>&#x8BC4;&#x8BBA;</span>
        </div>
      </div>
    </div>
  </SidebarPanel>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import SidebarPanel from './SidebarPanel.vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '\u8BD7\u610F\u8FDC\u65B9');
const siteDescription = computed(() => metaStore.siteInfo?.description || '\u8BB0\u5F55\u6BCF\u4E00\u6B65\u7684\u51C6\u5907\u4E0E\u52A8\u5FC3');
const avatarUrl = computed(() => metaStore.siteInfo?.avatarUrl);
const siteSummary = computed(() => metaStore.siteSummary);
</script>

<style scoped>
.profile {
  text-align: center;
}

.profile__avatar {
  width: 96px;
  height: 96px;
  border-radius: 24px;
  object-fit: cover;
  box-shadow: 0 16px 32px rgba(52, 84, 108, 0.2);
  margin-bottom: 16px;
}

.profile h4 {
  margin: 0;
  font-size: 1.2rem;
}

.profile__slogan {
  margin: 6px 0 12px;
  color: var(--accent-color);
  font-weight: 500;
}

.profile__desc {
  margin: 0;
  color: var(--text-color-secondary);
  font-size: 0.9rem;
  line-height: 1.6;
}

.profile__stats {
  display: flex;
  justify-content: space-between;
  margin-top: 18px;
  padding: 14px 18px;
  border-radius: 12px;
  background: rgba(76, 201, 176, 0.12);
}

.profile__stats strong {
  display: block;
  color: var(--accent-color);
}

.profile__stats span {
  font-size: 0.8rem;
  color: var(--text-color-secondary);
}
</style>
