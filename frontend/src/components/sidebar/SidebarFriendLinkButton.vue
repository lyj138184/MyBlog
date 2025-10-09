<template>
  <SidebarPanel class="friend-panel">
    <button type="button" class="friend-button" @click="navigate">
      <div class="friend-button__content">
        <div class="friend-button__icon">
          <el-icon><Connection /></el-icon>
        </div>
        <div>
          <h5>友站一览</h5>
          <p>投递你的站点，加入 Sara 的友圈</p>
        </div>
      </div>
      <el-icon><ArrowRight /></el-icon>
    </button>
  </SidebarPanel>
</template>

<script setup lang="ts">
// 友站入口按钮，指向留言申请友链。
import { ArrowRight, Connection } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import SidebarPanel from './SidebarPanel.vue';

const router = useRouter();

const navigate = () => {
  router.push('/guestbook');
};
</script>

<style scoped>
.friend-panel {
  padding: 0;
}

.friend-button {
  width: 100%;
  border: none;
  background: linear-gradient(135deg, rgba(76, 201, 176, 0.96), rgba(125, 211, 252, 0.9));
  color: #fff;
  padding: 24px 26px;
  border-radius: var(--border-radius);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  cursor: pointer;
  transition: var(--transition-default);
  box-shadow: 0 24px 38px rgba(76, 201, 176, 0.32);
}

.friend-button:hover {
  transform: translateY(-4px);
}

.friend-button__content {
  display: flex;
  align-items: center;
  gap: 18px;
  text-align: left;
}

.friend-button__icon {
  width: 48px;
  height: 48px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.4rem;
}

.friend-button h5 {
  margin: 0 0 6px;
  font-size: 1.05rem;
  font-weight: 600;
}

.friend-button p {
  margin: 0;
  font-size: 0.85rem;
  opacity: 0.85;
}
</style>
