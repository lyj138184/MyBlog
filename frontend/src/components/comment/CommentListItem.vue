<template>
  <li class="comment-item">
    <div class="comment-item__body">
      <div class="comment-item__avatar">
        <img v-if="comment.author?.avatar" :src="comment.author.avatar" :alt="comment.author.nickname" />
        <span v-else>{{ initials }}</span>
      </div>
      <div class="comment-item__content">
        <div class="comment-item__header">
          <span class="comment-item__name">{{ comment.author?.nickname || '&#x6E38;&#x5BA2;' }}</span>
          <span class="comment-item__time">{{ formatDate(comment.createTime) }}</span>
        </div>
        <p class="comment-item__text">{{ comment.content }}</p>
        <div class="comment-item__actions">
          <el-button text size="small" @click="handleReply">&#x56DE;&#x590D;</el-button>
        </div>
      </div>
    </div>
    <ul v-if="comment.replies?.length" class="comment-item__children">
      <CommentListItem
        v-for="reply in comment.replies"
        :key="reply.id"
        :comment="reply"
        @reply="$emit('reply', $event)"
      />
    </ul>
  </li>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { CommentItem } from '@/types';
import { formatDate } from '@/utils/format';

defineOptions({
  name: 'CommentListItem',
});

const props = defineProps<{
  comment: CommentItem;
}>();

const comment = computed(() => props.comment);

const emit = defineEmits<{
  (e: 'reply', comment: CommentItem): void;
}>();

const initials = computed(() => {
  const display = comment.value.author?.nickname || '\u6E38\u5BA2';
  return display.slice(0, 1).toUpperCase();
});

function handleReply() {
  emit('reply', comment.value);
}
</script>

<style scoped>
.comment-item__body {
  display: flex;
  gap: 16px;
}

.comment-item__avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(76, 201, 176, 0.12);
  color: var(--accent-color);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  overflow: hidden;
}

.comment-item__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-item__content {
  flex: 1;
}

.comment-item__header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.comment-item__name {
  font-weight: 600;
}

.comment-item__time {
  font-size: 0.8rem;
  color: var(--text-color-secondary);
}

.comment-item__text {
  margin: 0;
  line-height: 1.7;
  color: var(--text-color-primary);
  white-space: pre-wrap;
}

.comment-item__actions {
  margin-top: 8px;
}

.comment-item__children {
  list-style: none;
  margin: 16px 0 0 64px;
  padding-left: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  border-left: 2px dashed rgba(76, 201, 176, 0.2);
  padding-left: 18px;
}
</style>
