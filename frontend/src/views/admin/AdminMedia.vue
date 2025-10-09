<template>
  <div class="admin-media">
    <el-card class="admin-media__upload">
      <div class="admin-media__toolbar">
        <div class="admin-media__filters">
          <el-select
            v-model="platform"
            clearable
            placeholder="存储平台"
            style="width: 180px"
            @change="handleSearch"
          >
            <el-option
              v-for="item in platformOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
          <el-input
            v-model="keyword"
            placeholder="按名称搜索"
            style="width: 220px"
            clearable
            @keyup.enter.native="handleSearch"
          >
            <template #suffix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </div>
        <el-upload
          class="admin-media__uploader"
          drag
          :http-request="handleUpload"
          :show-file-list="false"
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或 <em>点击上传</em></div>
          <div class="el-upload__tip">文件将上传至配置的对象存储平台</div>
        </el-upload>
      </div>
    </el-card>

    <el-card class="admin-media__list" shadow="never">
      <el-row :gutter="16">
        <el-col v-for="item in media" :key="item.id" :sm="8" :md="6" :lg="4">
          <div class="admin-media__item">
            <div class="admin-media__thumb">
              <el-image v-if="isImage(item.contentType)" :src="item.url" fit="cover" :preview-src-list="[item.url]" />
              <div v-else class="admin-media__placeholder">
                <el-icon><Document /></el-icon>
                <span>{{ item.contentType || '文件' }}</span>
              </div>
            </div>
            <div class="admin-media__meta">
              <p class="admin-media__name" :title="item.originalName">{{ item.originalName || '未命名文件' }}</p>
              <p class="admin-media__info">{{ formatSize(item.sizeBytes) }} · {{ item.storagePlatform }}</p>
            </div>
            <div class="admin-media__actions">
              <el-button type="primary" text @click="copyUrl(item.url)">复制链接</el-button>
              <el-button type="danger" text @click="remove(item.id)">删除</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!media.length && !loading" description="暂无资源" />
      <div class="admin-media__pagination">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :page-size="pageSize"
          :current-page="page"
          :total="total"
          @current-change="load"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
// 媒体资源管理：上传、列表、删除。
import { ElMessage } from 'element-plus';
import { computed, ref } from 'vue';
import { Document, Search } from '@element-plus/icons-vue';
import { uploadMedia, fetchMediaList, deleteMedia } from '@/api/media';
import type { MediaResourceDTO, PageResult } from '@/types';

const media = ref<MediaResourceDTO[]>([]);
const page = ref(1);
const pageSize = ref(12);
const total = ref(0);
const loading = ref(false);
const platform = ref<string | undefined>();
const keyword = ref('');

const platformOptions = computed(() => {
  const set = new Set<string>();
  media.value.forEach((item) => {
    if (item.storagePlatform) {
      set.add(item.storagePlatform);
    }
  });
  return Array.from(set);
});

const load = async (targetPage = page.value) => {
  loading.value = true;
  try {
    const response = await fetchMediaList(targetPage, pageSize.value, platform.value, keyword.value.trim() || undefined);
    const payload = response.data ?? response;
    const data = payload as PageResult<MediaResourceDTO>;
    media.value = data.records;
    total.value = data.total;
    page.value = data.page;
  } finally {
    loading.value = false;
  }
};

const handleSearch = async () => {
  page.value = 1;
  await load(1);
};

const handleUpload = async (options: { file: File }) => {
  try {
    await uploadMedia(options.file);
    ElMessage.success('上传成功');
    await load(1);
  } catch (error: unknown) {
    ElMessage.error((error as Error).message || '上传失败');
  }
};

const remove = async (id: number) => {
  try {
    await deleteMedia(id);
    ElMessage.success('删除成功');
    await load(page.value);
  } catch (error: unknown) {
    ElMessage.error((error as Error).message || '删除失败');
  }
};

const copyUrl = async (url: string) => {
  try {
    await navigator.clipboard.writeText(url);
    ElMessage.success('链接已复制');
  } catch (error) {
    ElMessage.error('复制失败');
  }
};

const isImage = (contentType?: string) => contentType?.startsWith('image');

const formatSize = (size?: number) => {
  if (!size) return '0 KB';
  const kb = size / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} KB`;
  return `${(kb / 1024).toFixed(1)} MB`;
};

load();
</script>

<style scoped>
.admin-media {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.admin-media__upload {
  padding: 24px;
}

.admin-media__toolbar {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.admin-media__filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.admin-media__intro {
  margin-bottom: 16px;
  color: var(--text-color-secondary);
}

.admin-media__uploader {
  border: 2px dashed rgba(15, 23, 42, 0.16);
  border-radius: 18px;
  padding: 24px;
}

.admin-media__list {
  padding: 24px;
}

.admin-media__item {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 16px;
  border-radius: 18px;
  background: rgba(248, 250, 252, 0.9);
  box-shadow: 0 12px 24px rgba(32, 54, 95, 0.08);
}

.admin-media__thumb {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(240, 244, 248, 0.86);
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-media__placeholder {
  text-align: center;
  color: var(--text-color-secondary);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.admin-media__meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.admin-media__name {
  margin: 0;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-media__info {
  margin: 0;
  color: var(--text-color-secondary);
  font-size: 0.85rem;
}

.admin-media__actions {
  display: flex;
  justify-content: space-between;
}

.admin-media__pagination {
  margin-top: 24px;
  text-align: right;
}
</style>
