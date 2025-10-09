<template>
  <div class="auth">
    <div class="auth__background"></div>
    <div class="auth__container glass-panel">
      <div class="auth__visual">
        <img src="https://file.poetize.cn/assets/album-jiuzhaigou-1.jpg" alt="童话场景" />
      </div>
      <div class="auth__form">
        <h1>欢迎归来</h1>
        <p>登录后即可发布随笔、管理文章，让灵感持续闪耀。</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" size="large" show-password type="password" placeholder="请输入密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="userStore.loading" block @click="onSubmit">
              登录账号
            </el-button>
          </el-form-item>
        </el-form>
        <div class="auth__links">
          <RouterLink to="/contact">忘记密码？</RouterLink>
          <RouterLink to="/register">免费注册</RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 登录视图：呈现毛玻璃登录表单。
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useUserStore } from '@/store/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const formRef = ref<FormInstance>();
const form = reactive({
  username: '',
  password: '',
});

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
};

// 提交登录
const onSubmit = () => {
  if (!formRef.value) return;
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    try {
      await userStore.login(form.username, form.password);
      ElMessage.success('欢迎回来');
      const redirect = (route.query.redirect as string) || '/';
      router.push(redirect);
    } catch (error) {
      ElMessage.error('登录失败，请检查账户信息');
    }
  });
};
</script>

<style scoped>
.auth {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  overflow: hidden;
}

.auth__background {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(132, 250, 176, 0.35), rgba(143, 211, 244, 0.35));
  filter: blur(120px);
  z-index: 0;
}

.auth__container {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(280px, 360px) minmax(320px, 420px);
  overflow: hidden;
  border-radius: 32px;
  border: 1px solid rgba(255, 255, 255, 0.45);
  box-shadow: 0 32px 64px rgba(15, 23, 42, 0.2);
}

.auth__visual {
  display: none;
  position: relative;
}

.auth__visual img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.auth__form {
  padding: 48px 56px;
  background: rgba(255, 255, 255, 0.9);
}

.auth__form h1 {
  margin: 0 0 8px;
  font-size: 2.2rem;
}

.auth__form p {
  margin: 0 0 32px;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.auth__links {
  margin-top: 18px;
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
}

.auth__links a {
  color: var(--accent-color);
}

@media (min-width: 992px) {
  .auth__visual {
    display: block;
  }
}

@media (max-width: 820px) {
  .auth__container {
    grid-template-columns: minmax(0, 1fr);
  }
  .auth__form {
    padding: 40px 32px;
  }
}
</style>
