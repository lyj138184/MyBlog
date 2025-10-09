<template>
  <footer class="footer">
    <div class="footer__inner container">
      <div class="footer__brand">
        <h3>{{ siteTitle }}</h3>
        <p>{{ siteSubtitle }}</p>
        <p class="footer__desc">{{ siteDescription }}</p>
      </div>
      <div class="footer__meta">
        <div class="footer__stats">
          <span><strong>{{ siteSummary?.totalArticles ?? 0 }}</strong> &#x7BC7;&#x516C;&#x5F00;&#x6587;&#x7AE0;</span>
          <span><strong>{{ siteSummary?.totalViews ?? 0 }}</strong> &#x6B21;&#x88AB;&#x9605;&#x8BFB;</span>
          <span><strong>{{ siteSummary?.totalComments ?? 0 }}</strong> &#x6761;&#x8BC4;&#x8BBA;</span>
        </div>
        <p>&#x4ECA;&#x65E5; PV / UV&#xFF1A;{{ siteSummary?.todayPv ?? 0 }} / {{ siteSummary?.todayUv ?? 0 }}</p>
        <p>&#x00A9; {{ currentYear }} {{ siteTitle }}. All rights reserved.</p>
      </div>
      <div class="footer__links">
        <a
          v-for="link in friendLinks"
          :key="link.id"
          :href="link.siteUrl"
          target="_blank"
          rel="noopener"
        >
          {{ link.siteName }}
        </a>
        <a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener">&#x6E56;ICP&#x5907;2022001234&#x53F7;</a>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();
const currentYear = new Date().getFullYear();

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '\u52A8\u4EBA\u77AC\u95F4\u4E0E\u601D\u7EF4\u706F\u5854\u7684\u7ED3\u5408');
const siteDescription = computed(() => metaStore.siteInfo?.description || '\u5728\u8FD9\u91CC\uFF0C\u6211\u4EEC\u7528\u6587\u5B57\u8BB0\u5F55\u6280\u672F\u4E16\u754C\u548C\u751F\u6D3B\u7684\u590F\u6B4C\u3002');
const siteSummary = computed(() => metaStore.siteSummary);
const friendLinks = computed(() => metaStore.friendLinks.slice(0, 4));
</script>

<style scoped>
.footer {
  background: rgba(255, 255, 255, 0.92);
  border-top: 1px solid rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(16px);
  padding: 48px 0 40px;
  color: var(--text-color-secondary);
}

.footer__inner {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
  align-items: center;
}

.footer__brand h3 {
  margin: 0;
  color: var(--text-color-primary);
  font-size: 1.4rem;
}

.footer__brand p {
  margin: 8px 0 0;
}

.footer__desc {
  max-width: 360px;
  font-size: 0.9rem;
  line-height: 1.6;
}

.footer__meta {
  font-size: 0.9rem;
  line-height: 1.6;
}

.footer__stats {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 6px;
}

.footer__stats strong {
  color: var(--accent-color);
}

.footer__links {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 0.9rem;
}

.footer__links a {
  display: inline-block;
  color: var(--text-color-secondary);
  transition: var(--transition-default);
}

.footer__links a:hover {
  color: var(--accent-color);
}
</style>
