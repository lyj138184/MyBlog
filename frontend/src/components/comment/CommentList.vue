<template>
  <div class="comment-list card">
    <header class="comment-list__header">
      <h3>&#x8BC4;&#x8BBA; ({{ comments.length }})</h3>
      <el-button text size="small" @click="$emit('refresh')">
        &#x5237;&#x65B0;&#x5217;&#x8868;
      </el-button>
    </header>

    <el-skeleton v-if="loading" :rows="4" animated />
    <template v-else>
      <el-empty v-if="!comments.length" description="&#x6682;&#x65E0;&#x8BC4;&#x8BBA;&#xFF0C;&#x6B22;&#x8FCE;&#x53D1;&#x8868;&#x7B2C;&#x4E00;&#x6761;&#x89C2;&#x70B9;~" />
      <ul v-else class="comment-list__items">
        <CommentItem
          v-for="item in comments"
          :key="item.id"
          :comment="item"
          @reply="$emit('reply', $event)"
        />
      </ul>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { CommentItem as CommentItemType } from '@/types';
import CommentItem from './CommentListItem.vue';

defineProps<{
  comments: CommentItemType[];
  loading?: boolean;
}>();

defineEmits<{
  (e: 'reply', comment: CommentItemType): void;
  (e: 'refresh'): void;
}>();
</script>

<style scoped>
.comment-list {
  padding: 28px;
  margin-top: 32px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
}

.comment-list__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.comment-list__header h3 {
  margin: 0;
}

.comment-list__items {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
</style>
