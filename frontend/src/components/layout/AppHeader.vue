<template>
  <header :class="['toolbar', { 'toolbar--solid': toolbarSolid, 'toolbar--hidden': !showToolbar }]">
    <div class="toolbar__inner container">
      <RouterLink to="/" class="toolbar__logo">
        <img :src="logoUrl" :alt="siteTitle" />
        <div class="toolbar__title">
          <h1>{{ siteTitle }}</h1>
          <p>{{ siteSubtitle }}</p>
        </div>
      </RouterLink>

      <nav class="toolbar__nav" v-if="!isMobile">
        <ul>
          <li v-for="item in navItems" :key="item.label" class="toolbar__nav-item">
            <el-dropdown v-if="item.children?.length" trigger="hover" placement="bottom-start">
              <div class="toolbar__link">
                <span class="toolbar__icon">{{ item.icon }}</span>
                <span>{{ item.label }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="child in item.children" :key="child.label" @click.native="navigate(child.path)">
                    {{ child.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <RouterLink v-else :to="item.path" class="toolbar__link">
              <span class="toolbar__icon">{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </RouterLink>
          </li>
        </ul>
      </nav>

      <div class="toolbar__actions">
        <el-input
          v-if="!isMobile"
          v-model="keyword"
          placeholder="搜索内容"
          size="large"
          class="toolbar__search"
          @keyup.enter="onSearch"
        >
          <template #suffix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-dropdown v-if="isLoggedIn" trigger="click" @command="handleCommand">
          <div class="toolbar__avatar">
            <img :src="userAvatar" alt="用户头像" />
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="dashboard">后台面板</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <RouterLink v-else to="/login" class="toolbar__login">登录</RouterLink>

        <el-button
          class="toolbar__mobile-btn"
          :icon="Menu"
          circle
          v-if="isMobile"
          @click="drawer = true"
        />
      </div>
    </div>

    <el-drawer v-model="drawer" :with-header="false" size="70%" direction="ltr" custom-class="toolbar__drawer">
      <nav class="toolbar__drawer-nav">
        <ul>
          <li v-for="item in navItems" :key="item.label">
            <template v-if="item.children?.length">
              <p class="toolbar__drawer-title">{{ item.icon }} {{ item.label }}</p>
              <button
                v-for="child in item.children"
                :key="child.label"
                type="button"
                class="toolbar__drawer-link"
                @click="navigate(child.path, true)"
              >
                {{ child.label }}
              </button>
            </template>
            <button v-else type="button" class="toolbar__drawer-item" @click="navigate(item.path, true)">
              <span>{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </button>
          </li>
        </ul>
      </nav>
    </el-drawer>
  </header>
</template>

<script setup lang="ts">
// 导航栏组件：呈现顶部导航，支持滚动显隐与移动端抽屉。
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import type { RouteLocationRaw } from 'vue-router';
import { Menu, Search } from '@element-plus/icons-vue';
import { useMetaStore } from '@/store/meta';
import { useUserStore } from '@/store/user';
import { useUiStore } from '@/store/ui';

const router = useRouter();
const metaStore = useMetaStore();
const userStore = useUserStore();
const uiStore = useUiStore();

const keyword = ref('');
const drawer = ref(false);
const isMobile = ref(false);

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '三年沉淀，一生所爱');
const logoUrl = computed(() => metaStore.siteInfo?.logoUrl || '/logo.svg');
const userAvatar = computed(() => metaStore.siteInfo?.avatarUrl || '/default-avatar.png');
const isLoggedIn = computed(() => userStore.isTokenValid());

const showToolbar = computed(() => uiStore.showToolbar);
const toolbarSolid = computed(() => uiStore.toolbarSolid);

// 菜单配置，参考原项目的图标组合
const navItems = computed(() => [
  { label: '首页', icon: '🏡', path: '/' as RouteLocationRaw },
  {
    label: '记录',
    icon: '📒',
    path: '/archives',
    children: metaStore.categories.map((category) => ({
      label: category.name,
      path: { name: 'categories', query: { id: category.id } } as RouteLocationRaw,
    })),
  },
  { label: '随笔', icon: '🏖️', path: '/micro' as RouteLocationRaw },
  { label: '相册', icon: '📸', path: '/albums' as RouteLocationRaw },
  { label: '百宝箱', icon: '🧰', path: '/treasure' as RouteLocationRaw },
  { label: '留言', icon: '📪', path: '/guestbook' as RouteLocationRaw },
  { label: '联系我', icon: '💬', path: '/contact' as RouteLocationRaw },
]);

// 窗口尺寸监听
const handleResize = () => {
  isMobile.value = window.innerWidth < 1024;
};

onMounted(() => {
  handleResize();
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});

// 执行搜索
const onSearch = () => {
  const value = keyword.value.trim();
  if (!value) return;
  router.push({ name: 'search', query: { q: value } });
  keyword.value = '';
};

// 处理头像菜单
const handleCommand = (command: string) => {
  if (command === 'dashboard') {
    router.push('/admin');
  } else if (command === 'logout') {
    userStore.logout();
  }
};

// 路由跳转（可选关闭抽屉）
const navigate = (path: RouteLocationRaw, closeDrawer = false) => {
  router.push(path);
  if (closeDrawer) {
    drawer.value = false;
  }
};
</script>

<style scoped>
.toolbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 120;
  padding: 18px 0;
  transition: transform 0.4s ease, background 0.4s ease;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.9), rgba(255, 255, 255, 0.35));
}

.toolbar--hidden {
  transform: translateY(-120%);
}

.toolbar--solid {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(18px);
  box-shadow: 0 18px 38px rgba(44, 62, 80, 0.12);
}

.toolbar__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 12px 24px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: 0 24px 48px rgba(32, 54, 95, 0.12);
}

.toolbar__logo {
  display: flex;
  align-items: center;
  gap: 16px;
  color: inherit;
}

.toolbar__logo img {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  object-fit: cover;
  box-shadow: 0 16px 32px rgba(76, 201, 176, 0.3);
}

.toolbar__title h1 {
  margin: 0;
  font-size: 1.5rem;
}

.toolbar__title p {
  margin: 6px 0 0;
  font-size: 0.85rem;
  color: var(--text-color-secondary);
}

.toolbar__nav ul {
  display: flex;
  align-items: center;
  gap: 18px;
  list-style: none;
  padding: 0;
  margin: 0;
}

.toolbar__nav-item :deep(.el-dropdown) {
  display: inline-flex;
  align-items: center;
}

.toolbar__link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: var(--text-color-secondary);
  transition: transform 0.3s ease, color 0.3s ease;
}

.toolbar__link:hover {
  transform: translateY(-2px);
  color: var(--accent-color);
}

.toolbar__icon {
  font-size: 1rem;
}

.toolbar__actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.toolbar__search {
  width: 220px;
}

.toolbar__login {
  padding: 10px 20px;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--accent-color), var(--accent-color-light));
  color: #fff;
  box-shadow: 0 18px 32px rgba(76, 201, 176, 0.28);
}

.toolbar__avatar {
  width: 46px;
  height: 46px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 24px rgba(45, 130, 175, 0.28);
}

.toolbar__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.toolbar__mobile-btn {
  display: none;
}

.toolbar__drawer {
  background: rgba(255, 255, 255, 0.92);
}

.toolbar__drawer-nav ul {
  list-style: none;
  padding: 24px;
  margin: 0;
  display: grid;
  gap: 12px;
}

.toolbar__drawer-item,
.toolbar__drawer-link {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 12px 16px;
  border-radius: 16px;
  background: rgba(248, 250, 252, 0.9);
  border: none;
  font-size: 1rem;
  text-align: left;
}

.toolbar__drawer-title {
  margin: 8px 0;
  font-weight: 600;
}

@media (max-width: 1024px) {
  .toolbar__nav {
    display: none;
  }

  .toolbar__mobile-btn {
    display: inline-flex;
  }

  .toolbar__search {
    display: none;
  }
}

@media (max-width: 640px) {
  .toolbar__inner {
    padding: 10px 16px;
  }

  .toolbar__title h1 {
    font-size: 1.2rem;
  }

  .toolbar__title p {
    font-size: 0.75rem;
  }
}
</style>
