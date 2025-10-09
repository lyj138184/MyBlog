<template>
  <div class="admin-page">
    <div class="admin-page__header">
      <div class="admin-page__filters">
        <h2>&#x6587;&#x7AE0;&#x7BA1;&#x7406;</h2>
        <el-select v-model="statusFilter" placeholder="&#x7B5B;&#x9009;&#x72B6;&#x6001;" clearable style="width: 180px" @change="handleFilterChange">
          <el-option label="&#x5168;&#x90E8;" :value="''" />
          <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
        </el-select>
      </div>
      <el-button type="primary" @click="openCreate">&#x65B0;&#x5EFA;&#x6587;&#x7AE0;</el-button>
    </div>

    <el-table :data="articles" border style="width: 100%" v-loading="loading">
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="title" label="&#x6807;&#x9898;" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="&#x72B6;&#x6001;" width="120">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="category.name" label="&#x5206;&#x7C7B;" width="140" show-overflow-tooltip />
      <el-table-column prop="publishTime" label="&#x53D1;&#x5E03;&#x65F6;&#x95F4;" width="180">
        <template #default="{ row }">
          {{ row.publishTime ? formatDate(row.publishTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="views" label="&#x9605;&#x8BFB;" width="100" />
      <el-table-column prop="likes" label="&#x70B9;&#x8D5E;" width="100" />
      <el-table-column label="&#x64CD;&#x4F5C;" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row.id)">&#x7F16;&#x8F91;</el-button>
          <el-button size="small" type="danger" @click="confirmDelete(row.id)">&#x5220;&#x9664;</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="780px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="article-form">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="&#x57FA;&#x7840;&#x4FE1;&#x606F;" name="basic">
            <el-form-item label="&#x6807;&#x9898;" prop="title">
              <el-input v-model="form.title" placeholder="&#x8BF7;&#x8F93;&#x5165;&#x6587;&#x7AE0;&#x6807;&#x9898;" />
            </el-form-item>
            <el-form-item label="&#x6458;&#x8981;" prop="summary">
              <el-input v-model="form.summary" type="textarea" :rows="3" placeholder="&#x7B80;&#x77ED;&#x63CF;&#x8FF0;&#x6587;&#x7AE0;&#x6458;&#x8981;" />
            </el-form-item>
            <el-form-item label="&#x5C01;&#x9762;&#x56FE;">
              <div class="article-cover">
                <el-upload
                  class="article-cover__upload"
                  :show-file-list="false"
                  :http-request="handleCoverUpload"
                  :disabled="coverUploading"
                >
                  <el-button type="primary" :loading="coverUploading">&#x4E0A;&#x4F20;&#x5C01;&#x9762;</el-button>
                </el-upload>
                <el-input v-model="form.coverImage" placeholder="&#x6216;&#x586B;&#x5199;&#x5C01;&#x9762; URL" />
                <el-image v-if="form.coverImage" :src="form.coverImage" fit="cover" class="article-cover__preview" />
              </div>
            </el-form-item>
            <el-form-item label="&#x5206;&#x7C7B;">
              <el-select v-model="form.categoryId" placeholder="&#x9009;&#x62E9;&#x5206;&#x7C7B;" clearable filterable>
                <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="&#x6807;&#x7B7E;">
              <el-select v-model="form.tagIds" multiple placeholder="&#x9009;&#x62E9;&#x6807;&#x7B7E;" filterable>
                <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
              </el-select>
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="&#x6B63;&#x6587;&#x5185;&#x5BB9;" name="content">
            <el-form-item label="&#x5185;&#x5BB9;" prop="content">
              <el-input v-model="form.content" type="textarea" :rows="14" placeholder="&#x4F7F;&#x7528; Markdown &#x7F16;&#x5199;&#x5185;&#x5BB9;" />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="&#x53D1;&#x5E03;&#x8BBE;&#x7F6E;" name="settings">
            <el-form-item label="&#x72B6;&#x6001;" prop="status">
              <el-select v-model="form.status">
                <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="&#x53EF;&#x8BC4;&#x8BBA;">
              <el-switch v-model="form.allowComment" />
            </el-form-item>
            <el-form-item label="&#x9876;&#x7EA7;&#x63A8;&#x8350;">
              <el-switch v-model="form.isTop" />
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">&#x53D6;&#x6D88;</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">&#x4FDD;&#x5B58;</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import type { FormInstance, FormRules, UploadRequestOptions } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { ArticleAdminItem, ArticleDetail } from '@/types';
import {
  fetchAdminArticles,
  fetchAdminArticleDetail,
  createAdminArticle,
  updateAdminArticle,
  deleteAdminArticle,
} from '@/api/articles';
import { useMetaStore } from '@/store/meta';
import { formatDate } from '@/utils/format';
import { uploadMedia } from '@/api/media';

type ArticleStatusValue = 'DRAFT' | 'PUBLISHED' | 'PRIVATE' | 'RECYCLE';

const statusOptions: Array<{ label: string; value: ArticleStatusValue }> = [
  { label: '\u8349\u7A3F', value: 'DRAFT' },
  { label: '\u5DF2\u53D1\u5E03', value: 'PUBLISHED' },
  { label: '\u79C1\u5BC6', value: 'PRIVATE' },
  { label: '\u56DE\u6536\u7AD9', value: 'RECYCLE' },
];

const metaStore = useMetaStore();
const categories = computed(() => metaStore.categories);
const tags = computed(() => metaStore.tags);

const statusFilter = ref<ArticleStatusValue | ''>('');
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);
const articles = ref<ArticleAdminItem[]>([]);
const loading = ref(false);

const dialogVisible = ref(false);
const dialogTitle = ref('');
const submitting = ref(false);
const editingId = ref<number | null>(null);
const formRef = ref<FormInstance>();
const activeTab = ref<'basic' | 'content' | 'settings'>('basic');
const coverUploading = ref(false);

const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: undefined as number | undefined,
  tagIds: [] as number[],
  status: 'DRAFT' as ArticleStatusValue,
  allowComment: true,
  isTop: false,
});

const rules: FormRules = {
  title: [{ required: true, message: '\u8BF7\u8F93\u5165\u6587\u7AE0\u6807\u9898', trigger: 'blur' }],
  content: [{ required: true, message: '\u8BF7\u586B\u5199\u6587\u7AE0\u5185\u5BB9', trigger: 'blur' }],
  status: [{ required: true, message: '\u8BF7\u9009\u62E9\u72B6\u6001', trigger: 'change' }],
};

const handleCoverUpload = async (options: UploadRequestOptions) => {
  const file = options.file as File | undefined;
  if (!file) {
    ElMessage.error('\u672A\u627E\u5230\u4E0A\u4F20\u6587\u4EF6');
    return;
  }
  coverUploading.value = true;
  try {
    const response = await uploadMedia(file);
    const data = (response as any).data ?? response;
    form.coverImage = data.url;
    ElMessage.success('\u5C01\u9762\u4E0A\u4F20\u6210\u529F');
    options.onSuccess?.(data);
  } catch (error) {
    ElMessage.error('\u4E0A\u4F20\u5C01\u9762\u5931\u8D25');
    options.onError?.(error as any);
  } finally {
    coverUploading.value = false;
  }
};

const statusLabel = (value?: string) => statusOptions.find((item) => item.value === value)?.label ?? value ?? '-';
const statusTagType = (value?: string) => {
  switch (value) {
    case 'PUBLISHED':
      return 'success';
    case 'PRIVATE':
      return 'info';
    case 'RECYCLE':
      return 'warning';
    default:
      return 'info';
  }
};

const resetForm = () => {
  form.title = '';
  form.summary = '';
  form.content = '';
  form.coverImage = '';
  form.categoryId = undefined;
  form.tagIds = [];
  form.status = 'DRAFT';
  form.allowComment = true;
  form.isTop = false;
  activeTab.value = 'basic';
  editingId.value = null;
  formRef.value?.clearValidate();
};

const loadArticles = async () => {
  loading.value = true;
  try {
    const response = await fetchAdminArticles({
      status: statusFilter.value || undefined,
      page: page.value,
      size: pageSize.value,
    });
    const payload = (response as any).data ?? response;
    articles.value = payload.records;
    total.value = payload.total;
  } finally {
    loading.value = false;
  }
};

const openCreate = () => {
  resetForm();
  dialogTitle.value = '\u65B0\u5EFA\u6587\u7AE0';
  dialogVisible.value = true;
};

const openEdit = async (id: number) => {
  resetForm();
  dialogTitle.value = '\u7F16\u8F91\u6587\u7AE0';
  dialogVisible.value = true;
  loading.value = true;
  try {
    const response = await fetchAdminArticleDetail(id);
    const data = (response as any).data ?? response;
    const detail = data as ArticleDetail;
    editingId.value = detail.id;
    form.title = detail.title;
    form.summary = detail.summary ?? '';
    form.content = detail.content;
    form.coverImage = detail.coverImage ?? '';
    form.categoryId = detail.category?.id;
    form.tagIds = detail.tags?.map((tag) => tag.id) ?? [];
    form.status = (detail.status as ArticleStatusValue) ?? 'DRAFT';
    form.allowComment = detail.allowComment ?? true;
    form.isTop = detail.isTop ?? false;
  } catch (error) {
    ElMessage.error('\u6587\u7AE0\u8BE6\u60C5\u52A0\u8F7D\u5931\u8D25');
    dialogVisible.value = false;
  } finally {
    loading.value = false;
  }
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitting.value = true;
    try {
      const payload = {
        title: form.title.trim(),
        summary: form.summary.trim(),
        content: form.content,
        coverImage: form.coverImage.trim() || undefined,
        categoryId: form.categoryId,
        tagIds: form.tagIds,
        status: form.status,
        allowComment: form.allowComment,
        isTop: form.isTop,
      };
      if (editingId.value) {
        await updateAdminArticle(editingId.value, payload);
        ElMessage.success('\u6587\u7AE0\u66F4\u65B0\u6210\u529F');
      } else {
        await createAdminArticle(payload);
        ElMessage.success('\u6587\u7AE0\u521B\u5EFA\u6210\u529F');
      }
      dialogVisible.value = false;
      loadArticles();
    } catch (error) {
      ElMessage.error('\u4FDD\u5B58\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u518D\u8BD5');
    } finally {
      submitting.value = false;
    }
  });
};

const confirmDelete = (id: number) => {
  ElMessageBox.confirm('\u786E\u8BA4\u5220\u9664\u8BE5\u6587\u7AE0\u5417\uFF1F\u5220\u9664\u540E\u4E0D\u53EF\u64A4\u9500\u3002', '\u63D0\u793A', {
    type: 'warning',
  })
    .then(async () => {
      try {
        await deleteAdminArticle(id);
        ElMessage.success('\u5220\u9664\u6210\u529F');
        loadArticles();
      } catch (error) {
        ElMessage.error('\u5220\u9664\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u518D\u8BD5');
      }
    })
    .catch(() => undefined);
};

const handleFilterChange = () => {
  page.value = 1;
  loadArticles();
};

const handlePageChange = (nextPage: number) => {
  page.value = nextPage;
  loadArticles();
};

onMounted(async () => {
  try {
    await metaStore.loadMeta(metaStore.initialized);
  } catch (error) {
    // swallow meta load error, keep going
  }
  loadArticles();
});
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
}

.admin-page__filters {
  display: flex;
  align-items: center;
  gap: 16px;
}

.admin-page__pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
