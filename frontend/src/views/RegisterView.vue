<template>
  <div class="auth auth--register">
    <div class="auth__background"></div>
    <div class="auth__container glass-panel">
      <div class="auth__visual">
        <img src="https://file.poetize.cn/assets/album-life.jpg" alt="注册背景" />
      </div>
      <div class="auth__form">
        <h1>加入 POETIZE</h1>
        <p>创建账号即可收藏随笔、分享影像，与 Sara 一同探索更多灵感。</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" placeholder="3-32 个字符" />
          </el-form-item>
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" size="large" placeholder="你想让大家怎么称呼你？" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" size="large" placeholder="可用于找回密码" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" size="large" show-password placeholder="至少 6 位" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="userStore.loading" block @click="onSubmit">
              创建账号
            </el-button>
          </el-form-item>
        </el-form>
        <div class="auth__links">
          已有账号？<RouterLink to="/login">立即登录</RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 注册视图：提供账号注册入口。
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();

const formRef = ref<FormInstance>();
const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
});

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 32, message: '用户名长度为 3-32 位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
};

// 提交注册
const onSubmit = () => {
  if (!formRef.value) return;
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    try {
      await userStore.register({
        username: form.username,
        password: form.password,
        email: form.email,
        nickname: form.nickname,
      });
      ElMessage.success('欢迎加入，我们已为你登录');
      router.push('/');
    } catch (error) {
      ElMessage.error('注册失败，请稍后再试');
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

.auth--register .auth__background {
  background: radial-gradient(circle at 20% 20%, rgba(255, 189, 189, 0.4), transparent 55%),
    radial-gradient(circle at 80% 10%, rgba(143, 211, 244, 0.45), transparent 55%),
    rgba(255, 255, 255, 0.6);
}

.auth__background {
  position: absolute;
  inset: 0;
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
}

.auth__visual img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.auth__form {
  padding: 48px 56px;
  background: rgba(255, 255, 255, 0.92);
}

.auth__form h1 {
  margin: 0 0 8px;
  font-size: 2rem;
}

.auth__form p {
  margin: 0 0 32px;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.auth__links {
  margin-top: 18px;
  font-size: 0.9rem;
}

.auth__links a {
  color: var(--accent-color);
  margin-left: 8px;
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
