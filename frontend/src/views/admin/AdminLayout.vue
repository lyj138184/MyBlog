<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-layout__aside">
      <h2>&#x7BA1;&#x7406;&#x540E;&#x53F0;</h2>
      <el-menu router :default-active="activePath">
        <el-menu-item index="/admin">&#x4EEA;&#x8868;&#x76D8;</el-menu-item>
        <el-menu-item index="/admin/articles">&#x6587;&#x7AE0;&#x7BA1;&#x7406;</el-menu-item>
        <el-menu-item index="/admin/categories">&#x5206;&#x7C7B;&#x7BA1;&#x7406;</el-menu-item>
        <el-menu-item index="/admin/tags">&#x6807;&#x7B7E;&#x7BA1;&#x7406;</el-menu-item>
        <el-menu-item index="/admin/comments">&#x8BC4;&#x8BBA;&#x7BA1;&#x7406;</el-menu-item>
        <el-menu-item index="/admin/friend-links">&#x53CB;&#x94FE;&#x7BA1;&#x7406;</el-menu-item>
        <el-menu-item index="/admin/site">&#x7AD9;&#x70B9;&#x8BBE;&#x7F6E;</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-layout__header">
        <span>&#x6B22;&#x8FCE;&#x56DE;&#x6765;&#xFF0C;&#x7BA1;&#x7406;&#x5458;</span>
      </el-header>
      <el-main class="admin-layout__main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const activePath = computed(() => (route.path.startsWith('/admin') ? route.path || '/admin' : '/admin'));
</script>

<style scoped>
.admin-layout {
  min-height: calc(100vh - 160px);
  margin-top: 24px;
  background: rgba(255, 255, 255, 0.92);
  border-radius: 16px;
  overflow: hidden;
}

.admin-layout__aside {
  padding: 24px;
  background: linear-gradient(135deg, rgba(76, 201, 176, 0.18), rgba(33, 150, 243, 0.12));
}

.admin-layout__aside h2 {
  margin: 0 0 24px;
  color: var(--text-color-primary);
}

.admin-layout__header {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid rgba(76, 201, 176, 0.18);
}

.admin-layout__main {
  padding: 24px;
  background: rgba(243, 245, 247, 0.6);
}
</style>
