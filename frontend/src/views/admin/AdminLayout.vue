<template>
  <div class="admin-layout">
    <aside class="admin-layout__sidebar">
      <RouterLink to="/" class="admin-layout__brand">POETIZE 后台</RouterLink>
      <el-menu :default-active="active" class="admin-layout__menu" router>
        <el-menu-item index="/admin">
          <el-icon><PieChart /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/admin/articles">
          <el-icon><Document /></el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Tickets /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/tags">
          <el-icon><CollectionTag /></el-icon>
          <span>标签管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/comments">
          <el-icon><ChatDotSquare /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/micro-posts">
          <el-icon><EditPen /></el-icon>
          <span>随笔管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/albums">
          <el-icon><Camera /></el-icon>
          <span>相册管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/friend-links">
          <el-icon><Link /></el-icon>
          <span>友链管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/guestbook">
          <el-icon><MessageBox /></el-icon>
          <span>留言管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/media">
          <el-icon><Picture /></el-icon>
          <span>媒体资源</span>
        </el-menu-item>
        <el-menu-item index="/admin/site">
          <el-icon><Setting /></el-icon>
          <span>站点设置</span>
        </el-menu-item>
      </el-menu>
      <div class="admin-layout__actions">
        <el-button text type="primary" @click="goHome">返回前台</el-button>
      </div>
    </aside>

    <div class="admin-layout__content">
      <header class="admin-layout__header">
        <h2>{{ headerTitle }}</h2>
      </header>
      <main class="admin-layout__main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
// 后台布局：左侧菜单 + 顶部标题，对齐 poetize 管理后台结构。
import { computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  Camera,
  ChatDotSquare,
  CollectionTag,
  Document,
  EditPen,
  Link,
  MessageBox,
  PieChart,
  Picture,
  Setting,
  Tickets,
} from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();

const active = computed(() => route.path);

const headerTitle = computed(() => {
  const mapping: Record<string, string> = {
    '/admin': '仪表盘',
    '/admin/articles': '文章管理',
    '/admin/categories': '分类管理',
    '/admin/tags': '标签管理',
    '/admin/comments': '评论管理',
    '/admin/micro-posts': '随笔管理',
    '/admin/albums': '相册管理',
    '/admin/friend-links': '友链管理',
    '/admin/guestbook': '留言管理',
    '/admin/media': '媒体资源',
    '/admin/site': '站点设置',
  };
  return mapping[route.path] ?? '后台管理';
});

const goHome = () => {
  router.push('/');
};
</script>

<style scoped>
.admin-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  min-height: 100vh;
  background: var(--background-color);
}

.admin-layout__sidebar {
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.92), rgba(15, 23, 42, 0.75));
  color: #fff;
  display: flex;
  flex-direction: column;
  padding: 24px 18px;
}

.admin-layout__brand {
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 32px;
  color: #fff;
}

.admin-layout__menu {
  flex: 1;
  border-right: none;
  background: transparent;
  --el-menu-hover-text-color: var(--accent-color);
}

.admin-layout__menu :deep(.el-menu-item) {
  border-radius: 12px;
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.85);
}

.admin-layout__menu :deep(.el-menu-item.is-active) {
  background: rgba(76, 201, 176, 0.18);
  color: #fff;
}

.admin-layout__actions {
  margin-top: 24px;
  text-align: center;
}

.admin-layout__content {
  display: flex;
  flex-direction: column;
}

.admin-layout__header {
  padding: 24px 32px 12px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.08);
}

.admin-layout__header h2 {
  margin: 0;
  font-size: 1.6rem;
  color: var(--text-color-primary);
}

.admin-layout__main {
  padding: 24px 32px 48px;
  overflow: auto;
}

@media (max-width: 1024px) {
  .admin-layout {
    grid-template-columns: 220px 1fr;
  }
}

@media (max-width: 768px) {
  .admin-layout {
    grid-template-columns: 1fr;
  }

  .admin-layout__sidebar {
    position: fixed;
    inset: 0;
    flex-direction: column;
    z-index: 200;
    transform: translateX(-100%);
  }
}
</style>
