<template>
  <div class="admin-page">
    <div class="admin-page__header">
      <div class="admin-page__filters">
        <h2>友链管理</h2>
        <el-select v-model="status" placeholder="筛选状态" clearable style="width: 180px" @change="handleFilterChange">
          <el-option label="全部" :value="''" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
        </el-select>
      </div>
      <el-button type="primary" @click="openCreate">新增友链</el-button>
    </div>

    <el-table :data="links" border style="width: 100%" v-loading="loading">
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="siteName" label="站点名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="siteUrl" label="链接" min-width="200" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="120" />
      <el-table-column prop="priority" label="优先级" width="100" />
      <el-table-column prop="subscribe" label="订阅" width="80">
        <template #default="{ row }">
          <el-tag :type="row.subscribe ? 'success' : 'info'">{{ row.subscribe ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button
            size="small"
            type="success"
            @click="changeStatus(row, 'APPROVED')"
            :disabled="row.status === 'APPROVED'"
          >
            通过
          </el-button>
          <el-button
            size="small"
            type="warning"
            @click="changeStatus(row, 'REJECTED')"
            :disabled="row.status === 'REJECTED'"
          >
            拒绝
          </el-button>
          <el-button size="small" type="danger" @click="confirmDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑友链' : '新增友链'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="站点名称" prop="siteName">
          <el-input v-model="form.siteName" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="站点链接" prop="siteUrl">
          <el-input v-model="form.siteUrl" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="头像地址">
          <el-input v-model="form.avatarUrl" placeholder="https://example.com/logo.png" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="简单介绍" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-input-number v-model="form.priority" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-input v-model="form.category" placeholder="请输入分类，例如 FRIEND" />
        </el-form-item>
        <el-form-item label="订阅">
          <el-switch v-model="form.subscribe" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import {
  createFriendLink,
  deleteFriendLink,
  fetchAdminFriendLinks,
  updateFriendLink,
  updateFriendLinkStatus,
} from '@/api/meta';
import type { FriendLinkAdminItem, FriendLinkSavePayload, PageResult } from '@/types';
import { formatDate } from '@/utils/format';

const status = ref<string>('');
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);
const links = ref<FriendLinkAdminItem[]>([]);
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const editing = ref(false);
const currentId = ref<number | null>(null);
const formRef = ref<FormInstance>();

const form = reactive<FriendLinkSavePayload>({
  siteName: '',
  siteUrl: '',
  avatarUrl: '',
  description: '',
  priority: 0,
  category: 'FRIEND',
  subscribe: false,
});

const rules: FormRules = {
  siteName: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  siteUrl: [{ required: true, message: '请输入站点链接', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }],
};

const loadFriendLinks = async () => {
  loading.value = true;
  try {
    const payload: PageResult<FriendLinkAdminItem> = await fetchAdminFriendLinks({
      status: status.value || undefined,
      page: page.value,
      size: pageSize.value,
    });
    links.value = payload.records;
    total.value = payload.total;
  } catch (error) {
    ElMessage.error('友链数据加载失败');
  } finally {
    loading.value = false;
  }
};

const handleFilterChange = () => {
  page.value = 1;
  loadFriendLinks();
};

const handlePageChange = (nextPage: number) => {
  page.value = nextPage;
  loadFriendLinks();
};

const resetForm = () => {
  form.siteName = '';
  form.siteUrl = '';
  form.avatarUrl = '';
  form.description = '';
  form.priority = 0;
  form.category = 'FRIEND';
  form.subscribe = false;
  currentId.value = null;
};

const openCreate = () => {
  editing.value = false;
  resetForm();
  dialogVisible.value = true;
};

const openEdit = (row: FriendLinkAdminItem) => {
  editing.value = true;
  currentId.value = row.id;
  form.siteName = row.siteName;
  form.siteUrl = row.siteUrl;
  form.avatarUrl = row.avatarUrl || '';
  form.description = row.description || '';
  form.priority = row.priority ?? 0;
  form.category = row.category || 'FRIEND';
  form.subscribe = row.subscribe;
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitting.value = true;
    try {
      if (editing.value && currentId.value) {
        await updateFriendLink(currentId.value, form);
        ElMessage.success('友链更新成功');
      } else {
        await createFriendLink(form);
        ElMessage.success('友链创建成功');
      }
      dialogVisible.value = false;
      await loadFriendLinks();
    } catch (error) {
      ElMessage.error('操作失败，请稍后重试');
    } finally {
      submitting.value = false;
    }
  });
};

const changeStatus = async (row: FriendLinkAdminItem, nextStatus: string) => {
  try {
    await updateFriendLinkStatus(row.id, nextStatus);
    ElMessage.success('状态更新成功');
    await loadFriendLinks();
  } catch (error) {
    ElMessage.error('状态更新失败');
  }
};

const confirmDelete = (row: FriendLinkAdminItem) => {
  ElMessageBox.confirm(`确定删除友链「${row.siteName}」吗？删除后不可恢复。`, '提示', {
    type: 'warning',
  })
    .then(async () => {
      try {
        await deleteFriendLink(row.id);
        ElMessage.success('友链删除成功');
        await loadFriendLinks();
      } catch (error) {
        ElMessage.error('删除失败，请稍后重试');
      }
    })
    .catch(() => undefined);
};

const statusText = (value: string) => {
  switch (value) {
    case 'APPROVED':
      return '已通过';
    case 'REJECTED':
      return '已拒绝';
    case 'PENDING':
    default:
      return '待审核';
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

onMounted(loadFriendLinks);
</script>

<style scoped>
.admin-page__filters {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
