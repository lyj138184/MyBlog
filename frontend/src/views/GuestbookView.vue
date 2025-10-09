<template>
  <div class="guestbook">
    <section class="guestbook__hero">
      <div class="guestbook__overlay"></div>
      <div class="guestbook__hero-content container">
        <h1>留言树洞</h1>
        <p>把一路的心事、惊喜与灵感随风放飞，让它们在这里飘荡闪烁。</p>
      </div>
    </section>

    <div class="container guestbook__body">
      <section class="guestbook__wall">
        <div class="guestbook__stage">
          <div
            v-for="(message, index) in messages"
            :key="message.id"
            class="guestbook__bubble"
            :style="bubbleStyle(message, index)"
          >
            <strong>{{ message.nickname }}</strong>
            <p>{{ message.content }}</p>
          </div>
        </div>
      </section>

      <section class="guestbook__form glass-panel">
        <header>
          <h2>留下点什么吧</h2>
          <p>随意写下心情、祝福或灵感，选择喜欢的弹幕颜色，一起装点这个页面。</p>
        </header>
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="guestbook__form-body">
          <div class="guestbook__form-grid">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="怎么称呼你？" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="可选，用于收到回复" />
            </el-form-item>
          </div>
          <el-form-item label="网站">
            <el-input v-model="form.website" placeholder="https://" />
          </el-form-item>
          <el-form-item label="留言内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :autosize="{ minRows: 4, maxRows: 6 }"
              placeholder="想对 Sara 说什么？"
            />
          </el-form-item>
          <el-form-item label="弹幕颜色">
            <el-color-picker v-model="form.bubbleColor" show-alpha />
          </el-form-item>
          <div class="guestbook__form-actions">
            <el-button type="primary" round :loading="submitting" @click="submitMessage">发布留言</el-button>
          </div>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
// 留言墙视图：播放弹幕并提供留言输入。
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { fetchGuestbookMessages, createGuestbookMessage } from '@/api/guestbook';
import type { GuestbookMessageItem, GuestbookMessagePayload, PageResult } from '@/types';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const messages = ref<GuestbookMessageItem[]>([]);
const submitting = ref(false);

const form = reactive<GuestbookMessagePayload>({
  nickname: '',
  email: '',
  website: '',
  content: '',
  bubbleColor: '#5ad1b5',
});

const formRef = ref<FormInstance>();

const rules: FormRules = {
  nickname: [{ required: true, message: '请填写昵称', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  content: [{ required: true, message: '留言内容不能为空', trigger: 'blur' }],
};

const defaultColors = ['#5ad1b5', '#7c9cff', '#fbbf54', '#ff8fa2'];

const randomDuration = () => `${18 + Math.random() * 12}s`;
const randomDelay = (index: number) => `${(index % 6) * 1.2}s`;

// 计算弹幕的动画样式
const bubbleStyle = (message: GuestbookMessageItem, index: number) => {
  const rows = 6;
  const rowIndex = index % rows;
  const top = `calc(${(rowIndex / rows) * 100}% + ${rowIndex * 12}px)`;
  const color = message.bubbleColor || defaultColors[index % defaultColors.length];
  return {
    top,
    background: color,
    animationDuration: randomDuration(),
    animationDelay: randomDelay(index),
  };
};

// 加载留言列表
const loadMessages = async () => {
  const response = await fetchGuestbookMessages(1, 60);
  const payload = (response.data ?? response) as PageResult<GuestbookMessageItem>;
  messages.value = payload.records;
};

// 重置表单
const resetForm = () => {
  form.content = '';
  form.bubbleColor = defaultColors[Math.floor(Math.random() * defaultColors.length)];
  if (!userStore.isTokenValid()) {
    form.nickname = '';
    form.email = '';
    form.website = '';
  }
};

// 提交留言
const submitMessage = () => {
  if (!formRef.value) return;
  formRef.value.validate(async (valid) => {
    if (!valid) return;
    submitting.value = true;
    try {
      const response = await createGuestbookMessage({ ...form });
      const data = response.data ?? response;
      messages.value = [data, ...messages.value];
      ElMessage.success('留言已发送');
      resetForm();
    } finally {
      submitting.value = false;
    }
  });
};

onMounted(async () => {
  if (userStore.isTokenValid()) {
    form.nickname = 'Sara 的访客';
  }
  await loadMessages();
});
</script>

<style scoped>
.guestbook {
  padding-bottom: 80px;
}

.guestbook__hero {
  position: relative;
  min-height: 280px;
  background: linear-gradient(120deg, #84fab0, #8fd3f4);
  display: flex;
  align-items: flex-end;
  color: white;
}

.guestbook__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.72), rgba(15, 23, 42, 0.18));
}

.guestbook__hero-content {
  position: relative;
  z-index: 1;
  padding: 48px 0 64px;
}

.guestbook__hero-content h1 {
  margin: 0 0 12px;
  font-size: clamp(2.6rem, 6vw, 3.4rem);
}

.guestbook__hero-content p {
  margin: 0;
  max-width: 520px;
  font-size: 1.05rem;
  line-height: 1.8;
}

.guestbook__body {
  margin-top: -36px;
  display: grid;
  gap: 32px;
}

.guestbook__wall {
  position: relative;
  min-height: 320px;
  border-radius: 28px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: var(--glass-shadow);
}

.guestbook__stage {
  position: relative;
  width: 100%;
  height: 360px;
  overflow: hidden;
}

.guestbook__bubble {
  position: absolute;
  right: -40%;
  min-width: 220px;
  max-width: 320px;
  padding: 14px 18px;
  border-radius: 20px;
  color: #fff;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.18);
  animation-name: danmaku;
  animation-timing-function: linear;
  animation-iteration-count: infinite;
  backdrop-filter: blur(6px);
}

.guestbook__bubble strong {
  display: block;
  font-size: 1rem;
  margin-bottom: 6px;
}

.guestbook__bubble p {
  margin: 0;
  font-size: 0.9rem;
  line-height: 1.6;
}

@keyframes danmaku {
  from {
    transform: translateX(120%);
  }
  to {
    transform: translateX(-220%);
  }
}

.guestbook__form {
  padding: 32px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(255, 255, 255, 0.45);
  box-shadow: var(--glass-shadow);
}

.guestbook__form header h2 {
  margin: 0 0 8px;
}

.guestbook__form header p {
  margin: 0 0 24px;
  color: var(--text-color-secondary);
  max-width: 520px;
}

.guestbook__form-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.guestbook__form-grid {
  display: grid;
  gap: 16px;
}

@media (min-width: 720px) {
  .guestbook__form-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.guestbook__form-actions {
  display: flex;
  justify-content: flex-end;
}
</style>
