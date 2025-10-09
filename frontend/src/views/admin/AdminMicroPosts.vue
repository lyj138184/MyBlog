<template>
  <div class="admin-section">
    <div class="admin-section__header">
      <div>
        <h3>随笔管理</h3>
        <p class="admin-section__subtitle">查看、编辑与隐藏前台展示的随笔动态。</p>
      </div>
      <div class="admin-section__actions">
        <el-button :loading="loading" type="primary" @click="loadMicroPosts">刷新列表</el-button>
      </div>
    </div>

    <el-table :data="records" v-loading="loading" border class="micro-table">
      <el-table-column label="#" type="index" width="50" />
      <el-table-column label="内容" min-width="280">
        <template #default="{ row }">
          <p class="micro-table__content">{{ row.content }}</p>
          <div v-if="row.images?.length" class="micro-table__images">
            <el-tag v-for="img in row.images" :key="img" size="small" type="info">
              {{ img }}
            </el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="作者" width="160">
        <template #default="{ row }">
          <div class="micro-table__author">
            <img :src="row.author?.avatar || fallbackAvatar" alt="avatar" />
            <span>{{ row.author?.nickname || '访客' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="置顶" width="100" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.pinned" type="warning">置顶</el-tag>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="可见" width="120" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.visible"
            :loading="row._updating"
            @change="(value) => handleVisibilityChange(row, value)"
          />
        </template>
      </el-table-column>
      <el-table-column label="发布时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-popconfirm title="确认删除该随笔？" @confirm="removeMicroPost(row)">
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
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        background
        layout="total, sizes, prev, pager, next"
        @current-change="loadMicroPosts"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="editDialog.visible" title="编辑随笔" width="520px">
      <el-form :model="editDialog.form" label-position="top">
        <el-form-item label="随笔内容">
          <el-input v-model="editDialog.form.content" type="textarea" :autosize="{ minRows: 4, maxRows: 6 }" />
        </el-form-item>
        <el-form-item label="图片地址（每行一条）">
          <el-input
            v-model="editDialog.form.imagesText"
            type="textarea"
            :autosize="{ minRows: 3, maxRows: 5 }"
            placeholder="https://example.com/1.jpg"
          />
        </el-form-item>
        <div class="edit-dialog__toggles">
          <el-switch v-model="editDialog.form.pinned" active-text="置顶" />
          <el-switch v-model="editDialog.form.visible" active-text="可见" />
        </div>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialog.visible = false">取消</el-button>
          <el-button type="primary" :loading="editDialog.loading" @click="submitEdit">保存修改</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import {
  fetchAdminMicroPosts,
  updateAdminMicroPost,
  updateMicroPostVisibility,
  deleteAdminMicroPost,
} from '@/api/microPosts';
import type { MicroPostItem, MicroPostUpdatePayload, PageResult } from '@/types';
import { formatDate } from '@/utils/format';
import { useMetaStore } from '@/store/meta';

type TableMicroPost = MicroPostItem & { _updating?: boolean };

const metaStore = useMetaStore();

const loading = ref(false);
const records = ref<TableMicroPost[]>([]);
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
});

const editDialog = reactive({
  visible: false,
  loading: false,
  id: 0,
  form: {
    content: '',
    imagesText: '',
    pinned: false,
    visible: true,
  },
});

const fallbackAvatar = computed(
  () => metaStore.siteInfo?.avatarUrl || 'https://file.poetize.cn/assets/avatar.jpg'
);

const buildPayload = (): MicroPostUpdatePayload => {
  const images = editDialog.form.imagesText
    .split('\n')
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
  return {
    content: editDialog.form.content,
    images,
    pinned: editDialog.form.pinned,
    visible: editDialog.form.visible,
  };
};

const loadMicroPosts = async () => {
  loading.value = true;
  try {
    const response = await fetchAdminMicroPosts(pagination.page, pagination.size);
    const payload = (response.data ?? response) as PageResult<MicroPostItem>;
    records.value = payload.records.map((item) => ({ ...item, _updating: false }));
    pagination.total = payload.total;
  } catch (error) {
    ElMessage.error('加载随笔失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

const handleSizeChange = () => {
  pagination.page = 1;
  loadMicroPosts();
};

const handleVisibilityChange = async (row: TableMicroPost, value: boolean | string | number) => {
  const nextVisible = typeof value === 'boolean' ? value : Boolean(value);
  row._updating = true;
  try {
    await updateMicroPostVisibility(row.id, { visible: nextVisible });
    row.visible = nextVisible;
    ElMessage.success(nextVisible ? '已设为可见' : '已设为隐藏');
  } catch {
    ElMessage.error('更新可见性失败');
  } finally {
    row._updating = false;
  }
};

const openEditDialog = (row: TableMicroPost) => {
  editDialog.id = row.id;
  editDialog.form.content = row.content;
  editDialog.form.imagesText = (row.images || []).join('\n');
  editDialog.form.pinned = row.pinned;
  editDialog.form.visible = row.visible;
  editDialog.visible = true;
};

const submitEdit = async () => {
  if (!editDialog.form.content.trim()) {
    ElMessage.warning('内容不能为空');
    return;
  }
  editDialog.loading = true;
  try {
    const payload = buildPayload();
    const response = await updateAdminMicroPost(editDialog.id, payload);
    const updated = (response.data ?? response) as MicroPostItem;
    const index = records.value.findIndex((item) => item.id === editDialog.id);
    if (index >= 0) {
      records.value[index] = { ...updated, _updating: false };
    }
    ElMessage.success('随笔已更新');
    editDialog.visible = false;
  } catch {
    ElMessage.error('更新随笔失败');
  } finally {
    editDialog.loading = false;
  }
};

const removeMicroPost = async (row: TableMicroPost) => {
  try {
    await deleteAdminMicroPost(row.id);
    records.value = records.value.filter((item) => item.id !== row.id);
    pagination.total = Math.max(pagination.total - 1, 0);
    ElMessage.success('随笔已删除');
  } catch {
    ElMessage.error('删除失败，请稍后再试');
  }
};

onMounted(() => {
  loadMicroPosts();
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

.admin-section__actions {
  display: flex;
  gap: 12px;
}

.micro-table__content {
  margin: 0 0 8px;
  line-height: 1.6;
}

.micro-table__images {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.micro-table__author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.micro-table__author img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.admin-section__pagination {
  display: flex;
  justify-content: flex-end;
}

.edit-dialog__toggles {
  display: flex;
  gap: 16px;
  align-items: center;
}
</style>
