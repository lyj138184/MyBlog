<template>
  <div class="admin-section">
    <div class="admin-section__header">
      <div>
        <h3>留言墙管理</h3>
        <p class="admin-section__subtitle">审核访客留言、调整弹幕样式或移除不当内容。</p>
      </div>
      <div class="admin-section__filters">
        <el-select v-model="filters.status" placeholder="筛选状态" @change="handleStatusChange">
          <el-option label="全部状态" value="ALL" />
          <el-option label="已发布" value="PUBLISHED" />
          <el-option label="待审核" value="REVIEW" />
          <el-option label="已屏蔽" value="HIDDEN" />
        </el-select>
        <el-button :loading="loading" type="primary" @click="loadMessages">刷新</el-button>
      </div>
    </div>

    <el-table :data="records" v-loading="loading" border>
      <el-table-column type="index" width="60" />
      <el-table-column label="访客" width="160">
        <template #default="{ row }">
          <div class="guest-table__visitor">
            <span class="guest-table__nickname">{{ row.nickname }}</span>
            <small v-if="row.email">{{ row.email }}</small>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="内容" min-width="300">
        <template #default="{ row }">
          <p class="guest-table__content">{{ row.content }}</p>
          <el-tag v-if="row.website" size="small" type="info">{{ row.website }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="弹幕颜色" width="140">
        <template #default="{ row }">
          <div v-if="row.bubbleColor" class="guest-table__bubble">
            <span :style="{ background: row.bubbleColor }"></span>
            <code>{{ row.bubbleColor }}</code>
          </div>
          <span v-else>默认</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="140">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-dropdown trigger="click" @command="(command) => changeStatus(row, command)">
            <el-button size="small" type="primary">
              更新状态
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="PUBLISHED">设为发布</el-dropdown-item>
                <el-dropdown-item command="REVIEW">标记待审</el-dropdown-item>
                <el-dropdown-item command="HIDDEN">设为隐藏</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-popconfirm title="确认删除该留言？" @confirm="removeMessage(row)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="admin-section__pagination">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[20, 50, 100]"
        background
        layout="total, sizes, prev, pager, next"
        @current-change="loadMessages"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="editDialog.visible" title="编辑留言" width="480px">
      <el-form :model="editDialog.form" label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="editDialog.form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editDialog.form.email" />
        </el-form-item>
        <el-form-item label="个人网站">
          <el-input v-model="editDialog.form.website" placeholder="https://example.com" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="editDialog.form.content" type="textarea" :autosize="{ minRows: 3, maxRows: 5 }" />
        </el-form-item>
        <el-form-item label="弹幕颜色（HEX）">
          <el-input v-model="editDialog.form.bubbleColor" placeholder="#5ad1b5" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialog.visible = false">取消</el-button>
          <el-button type="primary" :loading="editDialog.loading" @click="submitEdit">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { ArrowDown } from '@element-plus/icons-vue';
import {
  fetchAdminGuestbookMessages,
  updateAdminGuestbookMessage,
  updateAdminGuestbookStatus,
  deleteAdminGuestbookMessage,
} from '@/api/guestbook';
import type {
  GuestbookMessageItem,
  GuestbookMessageUpdatePayload,
  GuestbookStatusPayload,
  PageResult,
} from '@/types';
import { formatDate } from '@/utils/format';

const loading = ref(false);
const records = ref<GuestbookMessageItem[]>([]);
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0,
});
const filters = reactive({
  status: 'ALL',
});

const editDialog = reactive({
  visible: false,
  loading: false,
  id: 0,
  form: {
    nickname: '',
    email: '',
    website: '',
    content: '',
    bubbleColor: '',
  } as GuestbookMessageUpdatePayload,
});

const statusLabel = (status: string) => {
  const map: Record<string, string> = {
    PUBLISHED: '已发布',
    REVIEW: '待审核',
    HIDDEN: '已隐藏',
  };
  return map[status] || status;
};

const statusType = (status: string) => {
  const map: Record<string, 'success' | 'warning' | 'info' | 'danger'> = {
    PUBLISHED: 'success',
    REVIEW: 'warning',
    HIDDEN: 'info',
  };
  return map[status] ?? 'info';
};

const loadMessages = async () => {
  loading.value = true;
  try {
    const response = await fetchAdminGuestbookMessages(pagination.page, pagination.size, filters.status);
    const payload = (response.data ?? response) as PageResult<GuestbookMessageItem>;
    records.value = payload.records;
    pagination.total = payload.total;
  } catch {
    ElMessage.error('加载留言失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

const handleSizeChange = () => {
  pagination.page = 1;
  loadMessages();
};

const handleStatusChange = () => {
  pagination.page = 1;
  loadMessages();
};

const openEditDialog = (row: GuestbookMessageItem) => {
  editDialog.id = row.id;
  editDialog.form = {
    nickname: row.nickname,
    email: row.email || '',
    website: row.website || '',
    content: row.content,
    bubbleColor: row.bubbleColor || '',
  };
  editDialog.visible = true;
};

const submitEdit = async () => {
  if (!editDialog.form.nickname.trim() || !editDialog.form.content.trim()) {
    ElMessage.warning('请填写完整的昵称与内容');
    return;
  }
  editDialog.loading = true;
  try {
    const response = await updateAdminGuestbookMessage(editDialog.id, editDialog.form);
    const updated = (response.data ?? response) as GuestbookMessageItem;
    const index = records.value.findIndex((item) => item.id === editDialog.id);
    if (index >= 0) {
      records.value[index] = updated;
    }
    ElMessage.success('留言已更新');
    editDialog.visible = false;
  } catch {
    ElMessage.error('更新留言失败');
  } finally {
    editDialog.loading = false;
  }
};

const changeStatus = async (row: GuestbookMessageItem, status: string) => {
  const payload: GuestbookStatusPayload = { status };
  try {
    const response = await updateAdminGuestbookStatus(row.id, payload);
    const updated = (response.data ?? response) as GuestbookMessageItem;
    const index = records.value.findIndex((item) => item.id === row.id);
    if (index >= 0) {
      records.value[index] = updated;
    }
    ElMessage.success('状态已更新');
  } catch {
    ElMessage.error('更新状态失败');
  }
};

const removeMessage = async (row: GuestbookMessageItem) => {
  try {
    await deleteAdminGuestbookMessage(row.id);
    records.value = records.value.filter((item) => item.id !== row.id);
    pagination.total = Math.max(pagination.total - 1, 0);
    ElMessage.success('留言已删除');
  } catch {
    ElMessage.error('删除留言失败');
  }
};

onMounted(() => {
  loadMessages();
});
</script>

<style scoped>
.admin-section {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.admin-section__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.admin-section__subtitle {
  margin: 4px 0 0;
  color: var(--text-color-secondary);
}

.admin-section__filters {
  display: flex;
  align-items: center;
  gap: 12px;
}

.guest-table__visitor {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.guest-table__nickname {
  font-weight: 600;
}

.guest-table__content {
  margin: 0 0 8px;
  line-height: 1.7;
}

.guest-table__bubble {
  display: flex;
  align-items: center;
  gap: 8px;
}

.guest-table__bubble span {
  display: inline-block;
  width: 22px;
  height: 22px;
  border-radius: 8px;
}

.admin-section__pagination {
  display: flex;
  justify-content: flex-end;
}
</style>
