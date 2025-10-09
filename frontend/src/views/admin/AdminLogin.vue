<template>
  <div class="admin-login">
    <el-card class="admin-login__card">
      <h2>&#x7BA1;&#x7406;&#x5458;&#x767B;&#x5F55;</h2>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="&#x7528;&#x6237;&#x540D;">
          <el-input v-model="form.username" size="large" placeholder="&#x8BF7;&#x8F93;&#x5165;&#x7528;&#x6237;&#x540D;" />
        </el-form-item>
        <el-form-item label="&#x5BC6;&#x7801;">
          <el-input v-model="form.password" type="password" size="large" placeholder="&#x8BF7;&#x8F93;&#x5165;&#x5BC6;&#x7801;" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="userStore.loading" size="large" block @click="onSubmit">
            &#x767B;&#x5F55;
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();

const form = reactive({
  username: '',
  password: '',
});

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('\u8BF7\u8F93\u5165\u7528\u6237\u540D\u548C\u5BC6\u7801');
    return;
  }
  try {
    await userStore.login(form.username, form.password);
    ElMessage.success('\u767B\u5F55\u6210\u529F');
    router.push({ name: 'admin-dashboard' });
  } catch (error) {
    ElMessage.error('\u767B\u5F55\u5931\u8D25\uFF0C\u8BF7\u68C0\u67E5\u8D26\u53F7\u4FE1\u606F');
  }
}
</script>

<style scoped>
.admin-login {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

.admin-login__card {
  width: min(480px, 100%);
  padding: 24px;
}

.admin-login__card h2 {
  text-align: center;
  margin-bottom: 24px;
}
</style>
