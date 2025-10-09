<template>
  <div class="admin-site">
    <el-card class="admin-site__card" shadow="hover">
      <template #header>
        <div class="admin-site__header">
          <span>站点设置</span>
          <el-button type="primary" :loading="saving" @click="submitForm">保存设置</el-button>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" :disabled="loading">
        <el-divider>基础信息</el-divider>
        <el-form-item label="站点名称" prop="webName">
          <el-input v-model="form.webName" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="站点标题" prop="webTitle">
          <el-input v-model="form.webTitle" placeholder="请输入站点标题" />
        </el-form-item>
        <el-form-item label="标语">
          <el-input v-model="form.slogan" placeholder="请输入站点标语" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="站点简介" />
        </el-form-item>

        <el-divider>视觉设置</el-divider>
        <el-form-item label="Logo 地址">
          <el-input v-model="form.logoUrl" placeholder="https://…" />
        </el-form-item>
        <el-form-item label="头像地址">
          <el-input v-model="form.avatarUrl" placeholder="https://…" />
        </el-form-item>
        <el-form-item label="背景图地址">
          <el-input v-model="form.backgroundImage" placeholder="https://…" />
        </el-form-item>

        <el-divider>公告与封面</el-divider>
        <el-form-item label="公告列表">
          <el-input
            v-model="form.noticesText"
            type="textarea"
            :rows="4"
            placeholder="一行一个公告，将在侧边栏滚动展示"
          />
        </el-form-item>
        <el-form-item label="随机封面">
          <el-input
            v-model="form.randomCoversText"
            type="textarea"
            :rows="4"
            placeholder="一行一个封面图地址，用于文章缺省封面"
          />
        </el-form-item>

        <el-divider>其它设置</el-divider>
        <el-form-item label="允许订阅">
          <el-switch v-model="form.enableSubscribe" />
        </el-form-item>
        <el-form-item label="扩展配置">
          <el-input
            v-model="form.extText"
            type="textarea"
            :rows="4"
            placeholder='JSON 格式，例如 {"github":"https://github.com"}'
          />
        </el-form-item>
        <el-form-item label="存储类型">
          <el-input
            v-model="form.storeTypesText"
            type="textarea"
            :rows="4"
            placeholder='JSON 格式，例如 {"local":true,"oss":false}'
          />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { fetchAdminSiteInfo, updateAdminSiteInfo } from '@/api/meta';
import type { SiteInfo, SiteInfoUpdatePayload } from '@/types';

const loading = ref(false);
const saving = ref(false);
const formRef = ref<FormInstance>();

const form = reactive({
  webName: '',
  webTitle: '',
  slogan: '',
  description: '',
  logoUrl: '',
  avatarUrl: '',
  backgroundImage: '',
  noticesText: '',
  randomCoversText: '',
  extText: '',
  storeTypesText: '',
  enableSubscribe: true,
});

const rules: FormRules = {
  webName: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  webTitle: [{ required: true, message: '请输入站点标题', trigger: 'blur' }],
};

const loadSiteInfo = async () => {
  loading.value = true;
  try {
    const payload: SiteInfo = await fetchAdminSiteInfo();
    form.webName = payload.webName ?? '';
    form.webTitle = payload.webTitle ?? '';
    form.slogan = payload.slogan ?? '';
    form.description = payload.description ?? '';
    form.logoUrl = payload.logoUrl ?? '';
    form.avatarUrl = payload.avatarUrl ?? '';
    form.backgroundImage = payload.backgroundImage ?? '';
    form.enableSubscribe = payload.enableSubscribe ?? true;
    form.noticesText = (payload.notices ?? []).join('\n');
    form.randomCoversText = (payload.randomCovers ?? []).join('\n');
    form.extText = payload.extra && Object.keys(payload.extra).length ? JSON.stringify(payload.extra, null, 2) : '';
    form.storeTypesText =
      payload.storeTypes && Object.keys(payload.storeTypes).length ? JSON.stringify(payload.storeTypes, null, 2) : '';
  } catch (error) {
    ElMessage.error('站点信息加载失败');
  } finally {
    loading.value = false;
  }
};

const parseJsonSafe = (value: string, fallback: Record<string, unknown>) => {
  if (!value.trim()) {
    return fallback;
  }
  try {
    return JSON.parse(value);
  } catch (error) {
    throw new Error('JSON 解析失败，请检查格式是否正确');
  }
};

const splitLines = (value: string) =>
  value
    .split('\n')
    .map((item) => item.trim())
    .filter((item) => item.length > 0);

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    let extPayload: Record<string, unknown> | undefined;
    let storeTypesPayload: Record<string, unknown> | undefined;
    try {
      extPayload = form.extText ? parseJsonSafe(form.extText, {}) : undefined;
      storeTypesPayload = form.storeTypesText ? parseJsonSafe(form.storeTypesText, {}) : undefined;
    } catch (error) {
      ElMessageBox.alert((error as Error).message, '格式错误', { type: 'error' });
      return;
    }

    const payload: SiteInfoUpdatePayload = {
      webName: form.webName.trim(),
      webTitle: form.webTitle.trim(),
      slogan: form.slogan.trim(),
      description: form.description.trim(),
      logoUrl: form.logoUrl.trim(),
      avatarUrl: form.avatarUrl.trim(),
      backgroundImage: form.backgroundImage.trim(),
      notices: splitLines(form.noticesText),
      randomCovers: splitLines(form.randomCoversText),
      ext: extPayload,
      storeTypes: storeTypesPayload,
      enableSubscribe: form.enableSubscribe,
    };

    saving.value = true;
    try {
      await updateAdminSiteInfo(payload);
      ElMessage.success('站点设置已更新');
      await loadSiteInfo();
    } catch (error) {
      ElMessage.error('保存失败，请稍后重试');
    } finally {
      saving.value = false;
    }
  });
};

onMounted(loadSiteInfo);
</script>

<style scoped>
.admin-site {
  display: flex;
  justify-content: center;
}

.admin-site__card {
  width: min(960px, 100%);
}

.admin-site__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  font-size: 1.1rem;
}
</style>
