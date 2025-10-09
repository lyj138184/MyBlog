<template>
  <div v-if="article">
    <ArticleHero :article="article" />
    <div class="article-detail container">
      <div class="article-detail__layout">
        <section class="article-detail__content glass-panel">
        <div class="article-detail__markdown markdown-body" v-html="renderedContent"></div>
        <div class="article-detail__actions">
          <el-button text @click="scrollToTop">
            <el-icon><Top /></el-icon>
            &#x8FD4;&#x56DE;&#x9876;&#x90E8;
          </el-button>
          <div class="article-detail__counters">
            <span><el-icon><View /></el-icon>{{ article.views }} &#x6B21;&#x9605;&#x8BFB;</span>
            <span><el-icon><Star /></el-icon>{{ article.likes }} &#x6B21;&#x70B9;&#x8D5E;</span>
          </div>
        </div>
        </section>
        <aside class="article-detail__sidebar">
          <SidebarPanel title="&#x7AE0;&#x8282;&#x76EE;&#x5F55;">
            <ul class="toc">
              <li
                v-for="item in tocItems"
                :key="item.id"
              :class="{ active: activeHeading === item.id }"
              @click="scrollToHeading(item.id)"
            >
              <span :style="{ paddingLeft: `${(item.level - 1) * 12}px` }">
                {{ item.text }}
              </span>
            </li>
          </ul>
        </SidebarPanel>
        <SidebarPanel title="&#x6587;&#x7AE0;&#x4FE1;&#x606F;">
          <ul class="article-meta">
            <li>
              <strong>&#x53D1;&#x5E03;&#x65F6;&#x95F4;</strong>
              <span>{{ article.publishTime ? formatDate(article.publishTime) : '&#x6682;&#x65E0;' }}</span>
            </li>
            <li>
              <strong>&#x6587;&#x7AE0;&#x5206;&#x7C7B;</strong>
              <span>{{ article.category?.name || '&#x672A;&#x5206;&#x7C7B;' }}</span>
            </li>
            <li>
              <strong>&#x6587;&#x7AE0;&#x6807;&#x7B7E;</strong>
              <span>
                <RouterLink
                  v-for="tag in article.tags"
                  :key="tag.id"
                  :to="{ name: 'tags', query: { id: tag.id } }"
                >
                  #{{ tag.name }}
                </RouterLink>
              </span>
            </li>
          </ul>
        </SidebarPanel>
        </aside>
      </div>

      <CommentEditor
        v-if="article.allowComment !== false"
        v-model="commentContent"
        :submitting="submitting"
        :reply-to="replyTarget"
        @submit="submitComment"
        @cancel-reply="replyTarget = null"
      />
      <CommentList :comments="comments" :loading="commentsLoading" @reply="onReply" @refresh="loadComments" />
    </div>
  </div>
  <el-skeleton v-else :rows="8" animated class="article-detail__loading container" />
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Top, View, Star } from '@element-plus/icons-vue';
import ArticleHero from '@/components/article/ArticleHero.vue';
import SidebarPanel from '@/components/sidebar/SidebarPanel.vue';
import CommentList from '@/components/comment/CommentList.vue';
import CommentEditor from '@/components/comment/CommentEditor.vue';
import {
  fetchArticleDetail,
  fetchArticleComments,
  postArticleComment,
  replyArticleComment,
  increaseArticleView,
} from '@/api/articles';
import type { ArticleDetail, CommentItem } from '@/types';
import { formatDate } from '@/utils/format';
import { getMarkdownRenderer } from '@/utils/markdown';
import { useUserStore } from '@/store/user';

type TocItem = { id: string; text: string; level: number };

const route = useRoute();
const userStore = useUserStore();
const renderer = getMarkdownRenderer();

const articleRef = ref<ArticleDetail | null>(null);
const article = computed(() => articleRef.value as ArticleDetail);

const renderedContent = ref('');
const tocItems = ref<TocItem[]>([]);
const activeHeading = ref('');

const comments = ref<CommentItem[]>([]);
const commentsLoading = ref(false);
const commentContent = ref('');
const replyTarget = ref<CommentItem | null>(null);
const submitting = ref(false);

const observer = new IntersectionObserver(
  (entries) => {
    const visible = entries.find((entry) => entry.isIntersecting);
    if (visible?.target?.id) {
      activeHeading.value = visible.target.id;
    }
  },
  { rootMargin: '-120px 0px -70% 0px', threshold: [0] }
);

async function loadArticle() {
  if (!route.params.id) return;
  const id = Number(route.params.id);
  try {
    const response = await fetchArticleDetail(id);
    articleRef.value = (response.data ?? response) as ArticleDetail;
    renderMarkdown(articleRef.value.content);
    await loadComments();
    increaseArticleView(id).catch(() => undefined);
    await nextTick(watchHeadings);
  } catch (error) {
    ElMessage.error('\u6587\u7AE0\u52A0\u8F7D\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u91CD\u8BD5');
  }
}

function renderMarkdown(source: string) {
  const tokens = renderer.parse(source, {});
  renderedContent.value = renderer.renderer.render(tokens, renderer.options, {});
  tocItems.value = tokens
    .map((token, index) => {
      if (token.type !== 'heading_open') return null;
      const level = Number(token.tag.replace('h', ''));
      const idAttr = token.attrs?.find(([name]) => name === 'id');
      const textToken = tokens[index + 1];
      const text =
        textToken?.children?.map((child) => child.content).join('') || textToken?.content || '';
      return idAttr ? { id: idAttr[1], text, level } : null;
    })
    .filter((item): item is TocItem => Boolean(item && item.text));
}

async function loadComments() {
  if (!route.params.id) return;
  commentsLoading.value = true;
  try {
    const response = await fetchArticleComments(Number(route.params.id));
    comments.value = (response.data ?? response) as CommentItem[];
  } finally {
    commentsLoading.value = false;
  }
}

async function submitComment() {
  if (!articleRef.value) return;
  if (!userStore.token || !userStore.isTokenValid()) {
    ElMessage.warning('\u9700\u8981\u767B\u5F55\u540E\u624D\u80FD\u53D1\u8868\u8BC4\u8BBA~');
    return;
  }
  if (!commentContent.value.trim()) {
    ElMessage.warning('\u8BC4\u8BBA\u5185\u5BB9\u4E0D\u80FD\u4E3A\u7A7A');
    return;
  }
  submitting.value = true;
  try {
    if (replyTarget.value) {
      await replyArticleComment(articleRef.value.id, replyTarget.value.id, {
        content: commentContent.value.trim(),
      });
    } else {
      await postArticleComment(articleRef.value.id, { content: commentContent.value.trim() });
    }
    commentContent.value = '';
    replyTarget.value = null;
    await loadComments();
    ElMessage.success('\u8BC4\u8BBA\u63D0\u4EA4\u6210\u529F');
  } catch (error) {
    ElMessage.error('\u8BC4\u8BBA\u53D1\u9001\u5931\u8D25\uFF0C\u8BF7\u7A0D\u540E\u518D\u8BD5');
  } finally {
    submitting.value = false;
  }
}

function onReply(comment: CommentItem) {
  replyTarget.value = comment;
  commentContent.value = `@${comment.author?.nickname || '游客'} `;
}

function scrollToHeading(id: string) {
  const el = document.getElementById(id);
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    activeHeading.value = id;
  }
}

function watchHeadings() {
  observer.disconnect();
  tocItems.value.forEach((item) => {
    const el = document.getElementById(item.id);
    if (el) {
      observer.observe(el);
    }
  });
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

onMounted(loadArticle);

watch(
  () => route.params.id,
  () => {
    articleRef.value = null;
    renderedContent.value = '';
    tocItems.value = [];
    loadArticle();
  }
);

onUnmounted(() => observer.disconnect());
</script>

<style scoped>
.article-detail {
  margin-top: -60px;
  position: relative;
  z-index: 2;
  padding-bottom: 80px;
}

.article-detail__layout {
  display: grid;
  gap: 32px;
  margin-bottom: 40px;
}

.article-detail__content {
  padding: 36px 40px;
  border-radius: 28px;
}

.article-detail__markdown :deep(img) {
  max-width: 100%;
  border-radius: 12px;
  margin: 16px 0;
}

.article-detail__markdown :deep(blockquote) {
  border-left: 4px solid var(--accent-color);
  padding-left: 20px;
  color: var(--text-color-secondary);
  background: rgba(76, 201, 176, 0.08);
  border-radius: 0 12px 12px 0;
}

.article-detail__actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 32px;
}

.article-detail__counters {
  display: flex;
  gap: 16px;
  color: var(--text-color-secondary);
}

.article-detail__counters span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.article-detail__sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.article-detail__sidebar :deep(.sidebar-panel) {
  border-radius: 24px;
}

.toc {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: var(--text-color-secondary);
}

.toc li {
  cursor: pointer;
  transition: var(--transition-default);
}

.toc li:hover,
.toc li.active {
  color: var(--accent-color);
  font-weight: 600;
}

.article-meta {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.article-meta li {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.article-meta strong {
  color: var(--text-color-secondary);
}

.article-meta span {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  text-align: right;
}

.article-detail__loading {
  margin-top: 48px;
}

@media (min-width: 1200px) {
  .article-detail__layout {
    grid-template-columns: minmax(0, 3fr) minmax(260px, 1fr);
  }
}

@media (max-width: 960px) {
  .article-detail__content {
    padding: 28px;
  }
}
</style>
