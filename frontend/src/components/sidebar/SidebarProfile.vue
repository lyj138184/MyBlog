<template>
  <SidebarPanel>
    <div class="profile glass-panel">
      <img v-if="avatarUrl" :src="avatarUrl" :alt="siteTitle" class="profile__avatar" />
      <h4>{{ siteTitle }}</h4>
      <p class="profile__slogan">{{ siteSubtitle }}</p>
      <p class="profile__desc">{{ siteDescription }}</p>

      <div class="profile__stats">
        <div class="profile__stat">
          <div class="profile__icon">
            <el-icon><Reading /></el-icon>
          </div>
          <div>
            <strong>{{ siteSummary?.totalArticles ?? 0 }}</strong>
            <span>文章</span>
          </div>
        </div>
        <div class="profile__stat">
          <div class="profile__icon">
            <el-icon><CollectionTag /></el-icon>
          </div>
          <div>
            <strong>{{ siteSummary?.totalCategories ?? 0 }}</strong>
            <span>分类</span>
          </div>
        </div>
        <div class="profile__stat">
          <div class="profile__icon">
            <el-icon><View /></el-icon>
          </div>
          <div>
            <strong>{{ siteSummary?.totalViews ?? 0 }}</strong>
            <span>访问</span>
          </div>
        </div>
      </div>

      <el-button class="profile__friend-button" round @click="applyFriendLink">
        添加友圈
      </el-button>
    </div>
  </SidebarPanel>
</template>

<script setup lang="ts">
// 个人简介卡片：展示站点概况及统计数据。
import { computed } from 'vue';
import { useRouter } from 'vue-router';
import { CollectionTag, Reading, View } from '@element-plus/icons-vue';
import SidebarPanel from './SidebarPanel.vue';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();
const router = useRouter();

const siteTitle = computed(() => metaStore.siteInfo?.webName || 'POETIZE');
const siteSubtitle = computed(() => metaStore.siteInfo?.slogan || '\u8BD7\u610F\u8FDC\u65B9');
const siteDescription = computed(() => metaStore.siteInfo?.description || '\u8BB0\u5F55\u6BCF\u4E00\u6B65\u7684\u51C6\u5907\u4E0E\u52A8\u5FC3');
const avatarUrl = computed(() => metaStore.siteInfo?.avatarUrl);
const siteSummary = computed(() => metaStore.siteSummary);

// 跳转到留言页引导申请友链
function applyFriendLink() {
  router.push('/guestbook');
}
</script>

<style scoped>

.profile {
  text-align: center;
  padding: 28px 24px;
  border-radius: 24px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.85), rgba(246, 252, 254, 0.66));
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
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin: 24px 0 18px;
}

.profile__stat {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.45);
  box-shadow: var(--glass-shadow-soft);
}

.profile__icon {
  width: 38px;
  height: 38px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(76, 201, 176, 0.16);
  color: var(--accent-color);
}

.profile__stat strong {
  display: block;
  color: var(--text-color-primary);
  font-size: 1.05rem;
}

.profile__stat span {
  font-size: 0.8rem;
  color: var(--text-color-secondary);
}

.profile__friend-button {
  width: 100%;
  margin-top: 6px;
  background: linear-gradient(135deg, var(--accent-color), var(--accent-color-light));
  color: #fff;
  border: none;
  box-shadow: 0 18px 32px rgba(76, 201, 176, 0.28);
}

.profile__friend-button:hover {
  filter: brightness(1.02);
}
</style>
