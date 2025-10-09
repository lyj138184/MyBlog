<template>
  <div class="admin-page">
    <div class="admin-page__header">
      <h2>&#x5206;&#x7C7B;&#x7BA1;&#x7406;</h2>
      <el-button type="primary" @click="openCreate">&#x65B0;&#x589E;&#x5206;&#x7C7B;</el-button>
    </div>

    <el-table :data="categories" border style="width: 100%">
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="name" label="&#x5206;&#x7C7B;&#x540D;&#x79F0;" min-width="180" />
      <el-table-column prop="description" label="&#x63CF;&#x8FF0;" min-width="220" show-overflow-tooltip />
      <el-table-column label="&#x64CD;&#x4F5C;" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">&#x7F16;&#x8F91;</el-button>
          <el-button size="small" type="danger" @click="confirmDelete(row)">&#x5220;&#x9664;</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editing ? '&#x7F16;&#x8F91;&#x5206;&#x7C7B;' : '&#x65B0;&#x589E;&#x5206;&#x7C7B;'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="&#x540D;&#x79F0;" prop="name">
          <el-input v-model="form.name" placeholder="&#x8BF7;&#x8F93;&#x5165;&#x5206;&#x7C7B;&#x540D;&#x79F0;" />
        </el-form-item>
        <el-form-item label="&#x63CF;&#x8FF0;" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="&#x8BF7;&#x8F93;&#x5165;&#x5206;&#x7C7B;&#x63CF;&#x8FF0;&#xFF08;&#x53EF;&#x9009;&#xFF09;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">&#x53D6;&#x6D88;</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">&#x4FDD;&#x5B58;</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { Category } from '@/types';
import { useMetaStore } from '@/store/meta';
import { createCategory, updateCategory, deleteCategory } from '@/api/meta';

const metaStore = useMetaStore();
const dialogVisible = ref(false);
const submitting = ref(false);
const editing = ref(false);
const formRef = ref<FormInstance>();
const currentId = ref<number | null>(null);

const form = reactive({
  name: '',
  description: '',
});

const rules: FormRules = {
  name: [
    { required: true, message: '\u8BF7\u8F93\u5165\u5206\u7C7B\u540D\u79F0', trigger: 'blur' },
    { min: 1, max: 128, message: '\u540D\u79F0\u957F\u5EA6\u9700\u5728 1-128 \u4E2A\u5B57\u7B26', trigger: 'blur' },
  ],
  description: [{ max: 255, message: '\u63CF\u8FF0\u4E0D\u80FD\u8D85\u8FC7 255 \u4E2A\u5B57\u7B26', trigger: 'blur' }],
};

const categories = computed<Category[]>(() => metaStore.categories);

const resetForm = () => {
  currentId.value = null;
  form.name = '';
  form.description = '';
};

const openCreate = () => {
  editing.value = false;
  resetForm();
  dialogVisible.value = true;
};

const openEdit = (row: Category) => {
  editing.value = true;
  currentId.value = row.id;
  form.name = row.name;
  form.description = row.description || '';
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitting.value = true;
    try {
      if (editing.value && currentId.value) {
        await updateCategory(currentId.value, {
          name: form.name.trim(),
          description: form.description.trim(),
        });
        ElMessage.success('\u5206\u7C7B\u66F4\u65B0\u6210\u529F');
      } else {
        await createCategory({
          name: form.name.trim(),
          description: form.description.trim(),
        });
        ElMessage.success('\u5206\u7C7B\u521B\u5EFA\u6210\u529F');
      }
      dialogVisible.value = false;
      await metaStore.loadMeta(true);
    } catch (error) {
      ElMessage.error('\u64CD\u4F5C\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u91CD\u8BD5');
    } finally {
      submitting.value = false;
    }
  });
};

const confirmDelete = (row: Category) => {
  const message = `\u786E\u5B9A\u5220\u9664\u5206\u7C7B\u300C${row.name}\u300D\u5417\uFF1F`;
  ElMessageBox.confirm(message, '\u63D0\u793A', {
    type: 'warning',
  })
    .then(async () => {
      try {
        await deleteCategory(row.id);
        ElMessage.success('\u5206\u7C7B\u5220\u9664\u6210\u529F');
        await metaStore.loadMeta(true);
      } catch (error) {
        ElMessage.error('\u5220\u9664\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u91CD\u8BD5');
      }
    })
    .catch(() => undefined);
};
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
</style>
