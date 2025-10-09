<template>
  <div class="admin-page">
    <div class="admin-page__header">
      <h2>&#x8BC4;&#x8BBA;&#x7BA1;&#x7406;</h2>
      <el-select v-model="status" placeholder="&#x7B5B;&#x9009;&#x72B6;&#x6001;" clearable style="width: 180px" @change="handleFilterChange">
        <el-option label="&#x5168;&#x90E8;" :value="''" />
        <el-option label="&#x5F85;&#x5BA1;&#x6838;" value="PENDING" />
        <el-option label="&#x5DF2;&#x901A;&#x8FC7;" value="APPROVED" />
        <el-option label="&#x5DF2;&#x62D2;&#x7EDD;" value="REJECTED" />
      </el-select>
    </div>

    <el-table :data="comments" border style="width: 100%" v-loading="loading">
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="articleTitle" label="&#x6240;&#x5C5E;&#x6587;&#x7AE0;" min-width="200" show-overflow-tooltip />
      <el-table-column prop="content" label="&#x8BC4;&#x8BBA;&#x5185;&#x5BB9;" min-width="220" show-overflow-tooltip />
      <el-table-column prop="userNickname" label="&#x7528;&#x6237;&#x6635;&#x79F0;" width="140" />
      <el-table-column prop="status" label="&#x72B6;&#x6001;" width="120">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="&#x521B;&#x5EFA;&#x65F6;&#x95F4;" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="&#x64CD;&#x4F5C;" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="changeStatus(row, 'APPROVED')" :disabled="row.status === 'APPROVED'">&#x901A;&#x8FC7;</el-button>
          <el-button size="small" @click="changeStatus(row, 'REJECTED')" :disabled="row.status === 'REJECTED'">&#x62D2;&#x7EDD;</el-button>
          <el-button size="small" type="danger" @click="confirmDelete(row)">&#x5220;&#x9664;</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="admin-page__pagination">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="page"
        :page-size="pageSize"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { CommentAdminItem } from '@/types';
import { formatDate } from '@/utils/format';
import { fetchAdminComments, setCommentStatus, deleteComment } from '@/api/articles';

const status = ref<string>('');
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);
const comments = ref<CommentAdminItem[]>([]);
const loading = ref(false);

const loadComments = async () => {
  loading.value = true;
  try {
    const response = await fetchAdminComments({
      status: status.value || undefined,
      page: page.value,
      size: pageSize.value,
    });
    const payload = (response as any).data ?? response;
    comments.value = payload.records;
    total.value = payload.total;
  } catch (error) {
    ElMessage.error('\u8BC4\u8BBA\u6570\u636E\u52A0\u8F7D\u5931\u8D25');
  } finally {
    loading.value = false;
  }
};

const handleFilterChange = () => {
  page.value = 1;
  loadComments();
};

const handlePageChange = (nextPage: number) => {
  page.value = nextPage;
  loadComments();
};

const changeStatus = async (row: CommentAdminItem, nextStatus: string) => {
  try {
    await setCommentStatus(row.id, nextStatus);
    ElMessage.success('\u72B6\u6001\u66F4\u65B0\u6210\u529F');
    loadComments();
  } catch (error) {
    ElMessage.error('\u72B6\u6001\u66F4\u65B0\u5931\u8D25');
  }
};

const confirmDelete = (row: CommentAdminItem) => {
  ElMessageBox.confirm('\u786E\u8BA4\u5220\u9664\u6B64\u6761\u8BC4\u8BBA\u5417\uFF1F\u5220\u9664\u540E\u4E0D\u53EF\u64A4\u9500\u3002', '\u63D0\u793A', {
    type: 'warning',
  })
    .then(async () => {
      try {
        await deleteComment(row.id);
        ElMessage.success('\u8BC4\u8BBA\u5220\u9664\u6210\u529F');
        loadComments();
      } catch (error) {
        ElMessage.error('\u5220\u9664\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u518D\u8BD5');
      }
    })
    .catch(() => undefined);
};

const statusText = (value: string) => {
  switch (value) {
    case 'APPROVED':
      return '\u5DF2\u901A\u8FC7';
    case 'REJECTED':
      return '\u5DF2\u62D2\u7EDD';
    case 'PENDING':
    default:
      return '\u5F85\u5BA1\u6838';
  }
};

const statusTagType = (value: string) => {
  switch (value) {
    case 'APPROVED':
      return 'success';
    case 'REJECTED':
      return 'danger';
    default:
      return 'warning';
  }
};

onMounted(loadComments);
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.admin-page__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.admin-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
