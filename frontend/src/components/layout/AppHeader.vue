<template>
  <header class="header">
    <div class="header__inner container" :style="heroStyle">
      <RouterLink to="/" class="header__logo">
        <img :src="logoUrl" :alt="siteTitle" />
        <div>
          <h1>{{ siteTitle }}</h1>
          <p>{{ siteSubtitle }}</p>
        </div>
      </RouterLink>
      <nav class="header__nav">
        <RouterLink v-for="item in navItems" :key="item.path" :to="item.path" class="header__link">
          {{ item.label }}
        </RouterLink>
      </nav>
      <div class="header__actions">
        <el-input
          v-model="keyword"
          placeholder="&#x641C;&#x7D22;&#x5185;&#x5BB9;"
          size="large"
          class="header__search"
          @keyup.enter="onSearch"
        >
          <template #suffix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <RouterLink to="/admin" class="header__admin">&#x7BA1;&#x7406;&#x540E;&#x53F0;</RouterLink>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';
import { Search } from '@element-plus/icons-vue';
import { useMetaStore } from '@/store/meta';

const router = useRouter();
const keyword = ref('');
const metaStore = useMetaStore();

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '\u6280\u672F\u4E0E\u7F8E\u597D\u751F\u6D3B\u7684\u7ED3\u5408');
const logoUrl = computed(() => metaStore.siteInfo?.logoUrl || '/logo.svg');
const heroStyle = computed(() => {
  if (!metaStore.heroBackground) return undefined;
  return {
    backgroundImage: `url(${metaStore.heroBackground})`,
    backgroundSize: 'cover',
    backgroundPosition: 'center',
  };
});

const navItems = computed(() => [
  { label: '\u9996\u9875', path: '/' },
  { label: '\u5F52\u6863', path: '/archives' },
  { label: '\u5206\u7C7B', path: '/categories' },
  { label: '\u6807\u7B7E', path: '/tags' },
  { label: '\u5173\u4E8E', path: '/about' },
]);

function onSearch() {
  const keywordValue = keyword.value.trim();
  if (!keywordValue) return;
  router.push({ name: 'search', query: { q: keywordValue } });
  keyword.value = '';
}
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.4);
  box-shadow: 0 12px 32px rgba(58, 92, 120, 0.08);
}

.header__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.65);
}

.header__logo {
  display: flex;
  align-items: center;
  gap: 16px;
  color: var(--text-color-primary);
  font-weight: 600;
  transition: var(--transition-default);
}

.header__logo img {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  object-fit: cover;
  box-shadow: 0 6px 18px rgba(76, 201, 176, 0.25);
}

.header__logo h1 {
  font-size: 1.4rem;
  margin: 0;
}

.header__logo p {
  margin: 4px 0 0;
  font-size: 0.85rem;
  color: var(--text-color-secondary);
}

.header__logo:hover {
  transform: translateY(-2px);
  color: var(--accent-color);
}

.header__nav {
  display: flex;
  align-items: center;
  gap: 24px;
}

.header__link {
  position: relative;
  font-weight: 500;
  color: var(--text-color-secondary);
  transition: var(--transition-default);
}

.header__link::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -6px;
  width: 100%;
  height: 2px;
  background: var(--accent-color);
  border-radius: 999px;
  transform: scaleX(0);
  transform-origin: right;
  transition: transform 0.25s ease;
}

.header__link:hover,
.header__link.router-link-active {
  color: var(--accent-color);
}

.header__link:hover::after,
.header__link.router-link-active::after {
  transform: scaleX(1);
  transform-origin: left;
}

.header__actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header__search {
  width: 220px;
}

.header__admin {
  padding: 10px 18px;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--accent-color), var(--accent-color-light));
  color: white;
  font-weight: 600;
  box-shadow: 0 8px 16px rgba(76, 201, 176, 0.28);
  transition: var(--transition-default);
}

.header__admin:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 28px rgba(76, 201, 176, 0.35);
}

@media (max-width: 960px) {
  .header__nav {
    display: none;
  }
  .header__search {
    display: none;
  }
}
</style>
