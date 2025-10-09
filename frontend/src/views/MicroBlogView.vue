<template>
  <div class="micro">
    <div class="container">
      <section v-if="isLoggedIn" class="micro__publisher glass-panel">
        <header>
          <h2>说点新鲜事</h2>
          <p>记录此刻的灵感，配上一两张图片更精彩。</p>
        </header>
        <el-form :model="publisher" label-position="top" class="micro__form">
          <el-form-item label="随笔内容">
            <el-input
              v-model="publisher.content"
              type="textarea"
              :autosize="{ minRows: 3, maxRows: 6 }"
              placeholder="今天发生了什么有趣的事？"
            />
          </el-form-item>
          <el-form-item label="图片链接">
            <div class="micro__image-input">
              <el-input v-model="imageUrl" placeholder="https://" @keyup.enter.native.prevent="addImage" />
              <el-button type="primary" @click="addImage">添加</el-button>
            </div>
            <ul v-if="publisher.images.length" class="micro__image-list">
              <li v-for="(url, index) in publisher.images" :key="url">
                <img :src="url" alt="预览" />
                <el-icon @click="removeImage(index)"><Close /></el-icon>
              </li>
            </ul>
          </el-form-item>
          <el-form-item label="或直接上传图片">
            <el-upload
              class="micro__upload"
              drag
              multiple
              :show-file-list="false"
              :http-request="handleImageUpload"
            >
              <div class="micro__upload-inner">
                <el-icon><UploadFilled /></el-icon>
                <p>拖拽或点击上传（将同步保存至对象存储）</p>
              </div>
            </el-upload>
          </el-form-item>
          <div class="micro__form-actions">
            <el-switch v-model="publisher.pinned" active-text="置顶" />
            <el-button type="primary" :loading="publishing" @click="submitPost">发送随笔</el-button>
          </div>
        </el-form>
      </section>

      <section class="micro__stream">
        <el-empty v-if="!loading && !microPosts.length" description="还没有随笔，快来发布第一条吧～" />
        <div class="micro__waterfall" v-else>
          <article
            v-for="post in microPosts"
            :key="post.id"
            :id="`post-${post.id}`"
            class="micro-card glass-panel"
          >
            <header class="micro-card__header">
              <div class="micro-card__avatar">
                <img :src="post.author?.avatar || fallbackAvatar" :alt="post.author?.nickname" />
              </div>
              <div>
                <h3>{{ post.author?.nickname || '访客' }}</h3>
                <time>{{ formatDate(post.createTime) }}</time>
              </div>
            </header>
            <p class="micro-card__content">{{ post.content }}</p>
            <div v-if="post.images?.length" class="micro-card__images">
              <el-image
                v-for="image in post.images"
                :key="image"
                :src="image"
                :preview-src-list="post.images"
                fit="cover"
              />
            </div>
            <footer class="micro-card__actions">
              <button
                type="button"
                class="micro-card__action-btn"
                :disabled="post._liking"
                @click="like(post)"
              >
                <el-icon><StarFilled /></el-icon>
                <span>{{ post.likeCount }}</span>
              </button>
              <button type="button" class="micro-card__action-btn" @click="openCommentHint">
                <el-icon><ChatDotSquare /></el-icon>
                <span>{{ post.commentCount }}</span>
              </button>
              <button
                type="button"
                class="micro-card__action-btn"
                :disabled="post._sharing"
                @click="share(post)"
              >
                <el-icon><Share /></el-icon>
                <span>{{ post.shareCount }}</span>
              </button>
            </footer>
          </article>
        </div>
        <div v-if="hasMore" class="micro__load-more">
          <el-button :loading="loading" round @click="loadMore">加载更多</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
// 随笔时间轴视图：展示瀑布流列表并支持快速发布随笔。
import { ChatDotSquare, Close, Share, StarFilled, UploadFilled } from '@element-plus/icons-vue';
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchMicroPosts, createMicroPost, likeMicroPost, shareMicroPost } from '@/api/microPosts';
import { uploadMedia } from '@/api/media';
import type { MicroPostItem, PageResult } from '@/types';
import { useMetaStore } from '@/store/meta';
import { useUserStore } from '@/store/user';
import { formatDate } from '@/utils/format';

const metaStore = useMetaStore();
const userStore = useUserStore();

type TimelinePost = MicroPostItem & { _liking?: boolean; _sharing?: boolean };

const microPosts = ref<TimelinePost[]>([]);
const page = ref(1);
const totalPages = ref(1);
const loading = ref(false);
const publishing = ref(false);

const publisher = reactive({
  content: '',
  images: [] as string[],
  pinned: false,
});

const imageUrl = ref('');

const isLoggedIn = computed(() => userStore.isTokenValid());
const fallbackAvatar = computed(
  () => metaStore.siteInfo?.avatarUrl || 'https://file.poetize.cn/assets/avatar.jpg'
);

const hasMore = computed(() => page.value < totalPages.value);

const mapResponse = (response: PageResult<MicroPostItem>) => {
  if (!Array.isArray(response.records)) {
    return { records: [], totalPages: 1 };
  }
  return response;
};

// 拉取随笔列表
const loadMicroPosts = async (reset = false) => {
  if (loading.value) return;
  loading.value = true;
  try {
    const response = await fetchMicroPosts(page.value, 8);
    const payload = mapResponse(response.data ?? response);
    totalPages.value = payload.totalPages;
    const mapped = payload.records.map((record) => ({
      ...record,
      _liking: false,
      _sharing: false,
    }));
    microPosts.value = reset ? mapped : [...microPosts.value, ...mapped];
  } finally {
    loading.value = false;
  }
};

// 加载下一页
const loadMore = () => {
  if (!hasMore.value) return;
  page.value += 1;
  loadMicroPosts();
};

// 添加图片地址
const addImage = () => {
  const value = imageUrl.value.trim();
  if (!value) return;
  publisher.images.push(value);
  imageUrl.value = '';
};

// 移除已选图片
const removeImage = (index: number) => {
  publisher.images.splice(index, 1);
};

// 清理发布表单
const resetPublisher = () => {
  publisher.content = '';
  publisher.images = [];
  publisher.pinned = false;
};

// 提交随笔
const submitPost = async () => {
  if (!publisher.content.trim()) {
    ElMessage.warning('写点什么再发布吧～');
    return;
  }
  publishing.value = true;
  try {
    const response = await createMicroPost({
      content: publisher.content,
      images: publisher.images,
      pinned: publisher.pinned,
    });
    const data = response.data ?? response;
    data.images = data.images ?? [];
    microPosts.value = [{ ...data, _liking: false, _sharing: false }, ...microPosts.value];
    resetPublisher();
    ElMessage.success('随笔发布成功');
  } finally {
    publishing.value = false;
  }
};

// 上传图片到对象存储
const handleImageUpload = async (options: { file: File }) => {
  try {
    const response = await uploadMedia(options.file);
    const data = response.data ?? response;
    if (!publisher.images.includes(data.url)) {
      publisher.images.push(data.url);
    }
    ElMessage.success('图片上传成功');
  } catch (error: unknown) {
    ElMessage.error((error as Error).message || '上传失败，请稍后再试');
  }
};

// 点赞随笔
const like = async (post: TimelinePost) => {
  if (post._liking) return;
  post._liking = true;
  try {
    const response = await likeMicroPost(post.id);
    const data = response.data ?? response;
    Object.assign(post, data, { _liking: false, _sharing: post._sharing });
    ElMessage.success('谢谢你的喜欢');
  } catch (error) {
    post._liking = false;
    ElMessage.error('点赞失败，请稍后再试');
  }
};

// 分享随笔
const share = async (post: TimelinePost) => {
  if (post._sharing) return;
  post._sharing = true;
  try {
    const response = await shareMicroPost(post.id);
    const data = response.data ?? response;
    Object.assign(post, data, { _liking: post._liking, _sharing: false });
    await navigator.clipboard.writeText(`${window.location.origin}/micro#post-${post.id}`).catch(() => undefined);
    ElMessage.success('分享记录成功');
  } catch (error) {
    post._sharing = false;
    ElMessage.error('分享失败，请稍后再试');
  }
};

const openCommentHint = () => {
  ElMessage.info('评论功能正在规划中，可先前往留言墙互动～');
};

onMounted(async () => {
  await loadMicroPosts(true);
});
</script>

<style scoped>
.micro {
  padding: 48px 0 80px;
}

.micro__publisher {
  margin-bottom: 40px;
  padding: 28px 32px;
}

.micro__publisher header h2 {
  margin: 0 0 6px;
}

.micro__publisher header p {
  margin: 0 0 24px;
  color: var(--text-color-secondary);
}

.micro__form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.micro__image-input {
  display: flex;
  gap: 12px;
}

.micro__image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  list-style: none;
  margin: 14px 0 0;
  padding: 0;
}

.micro__image-list li {
  position: relative;
  width: 96px;
  height: 96px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 24px rgba(45, 100, 165, 0.2);
}

.micro__image-list img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.micro__image-list .el-icon {
  position: absolute;
  top: 6px;
  right: 6px;
  background: rgba(15, 23, 42, 0.6);
  color: #fff;
  border-radius: 50%;
  cursor: pointer;
  padding: 4px;
}

.micro__upload {
  width: 100%;
}

.micro__upload-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px;
  border-radius: 16px;
  border: 1px dashed rgba(76, 201, 176, 0.24);
  background: rgba(255, 255, 255, 0.28);
  color: var(--text-color-secondary);
  min-height: 120px;
}

.micro__form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.micro__stream {
  position: relative;
}

.micro__waterfall {
  column-count: 1;
  column-gap: 24px;
}

@media (min-width: 768px) {
  .micro__waterfall {
    column-count: 2;
  }
}

@media (min-width: 1200px) {
  .micro__waterfall {
    column-count: 3;
  }
}

.micro-card {
  display: inline-block;
  width: 100%;
  margin: 0 0 24px;
  padding: 24px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(255, 255, 255, 0.36);
  box-shadow: var(--glass-shadow-soft);
  break-inside: avoid;
}

.micro-card__header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 12px;
}

.micro-card__avatar {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 24px rgba(45, 130, 175, 0.22);
}

.micro-card__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.micro-card__header h3 {
  margin: 0;
  font-size: 1.05rem;
}

.micro-card__header time {
  display: block;
  font-size: 0.8rem;
  color: var(--text-color-secondary);
}

.micro-card__content {
  margin: 0 0 12px;
  color: var(--text-color-primary);
  line-height: 1.7;
  white-space: pre-line;
}

.micro-card__images {
  display: grid;
  gap: 10px;
  margin-bottom: 14px;
}

.micro-card__images .el-image {
  width: 100%;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 14px 28px rgba(45, 100, 165, 0.18);
}

.micro-card__actions {
  display: flex;
  gap: 16px;
  font-size: 0.9rem;
  align-items: center;
}

.micro-card__action-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  border-radius: 999px;
  border: 1px solid rgba(76, 201, 176, 0.2);
  background: rgba(76, 201, 176, 0.12);
  color: var(--text-color-primary);
  cursor: pointer;
  transition: var(--transition-default);
}

.micro-card__action-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 26px rgba(76, 201, 176, 0.2);
}

.micro-card__action-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.micro__load-more {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
