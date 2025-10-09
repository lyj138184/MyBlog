<template>
  <div class="floating-stack">
    <el-tooltip effect="dark" content="返回首页" placement="left">
      <button type="button" class="floating-button" @click="goHome">
        <el-icon><House /></el-icon>
      </button>
    </el-tooltip>

    <el-tooltip effect="dark" :content="themeTooltip" placement="left">
      <button type="button" class="floating-button" @click="toggleTheme">
        <el-icon>
          <Sunny v-if="currentTheme === 'light'" />
          <Moon v-else />
        </el-icon>
      </button>
    </el-tooltip>

    <transition name="fade">
      <el-tooltip v-if="showScrollTop" effect="dark" content="回到顶部" placement="left">
        <button type="button" class="floating-button" @click="scrollToTop">
          <el-icon><ArrowUp /></el-icon>
        </button>
      </el-tooltip>
    </transition>
  </div>
</template>

<script setup lang="ts">
// 浮动操作按钮组件：控制返回首页、主题切换与回到顶部。
import { ArrowUp, House, Moon, Sunny } from '@element-plus/icons-vue';
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';

const THEME_STORAGE_KEY = 'poetize_theme';

const router = useRouter();
const currentTheme = ref<'light' | 'dark'>('light');
const showScrollTop = ref(false);

const applyTheme = (theme: 'light' | 'dark') => {
  currentTheme.value = theme;
  document.documentElement.setAttribute('data-theme', theme);
  localStorage.setItem(THEME_STORAGE_KEY, theme);
};

// 切换明暗主题
const toggleTheme = () => {
  applyTheme(currentTheme.value === 'light' ? 'dark' : 'light');
};

// 跳转首页
const goHome = () => {
  router.push('/');
};

// 平滑滚动到顶部
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const themeTooltip = computed(() => (currentTheme.value === 'light' ? '切换至夜间模式' : '切换至日间模式'));

const handleScroll = () => {
  showScrollTop.value = window.scrollY > 360;
};

onMounted(() => {
  const stored = localStorage.getItem(THEME_STORAGE_KEY) as 'light' | 'dark' | null;
  applyTheme(stored === 'dark' ? 'dark' : 'light');
  window.addEventListener('scroll', handleScroll, { passive: true });
  handleScroll();
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
});
</script>
