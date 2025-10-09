<template>
  <div class="comment-editor card">
    <header class="comment-editor__header">
      <h3>{{ title }}</h3>
      <span v-if="replyTarget" class="comment-editor__reply">
        &#x56DE;&#x590D;&#x7ED9;{{ replyTarget.author?.nickname || '&#x6E38;&#x5BA2;' }}
      </span>
    </header>
    <el-input
      v-model="localValue"
      type="textarea"
      :rows="6"
      resize="none"
      placeholder="&#x8BF7;&#x7559;&#x4E0B;&#x4F60;&#x7684;&#x89C2;&#x70B9;~"
    />
    <div class="comment-editor__actions">
      <el-button text size="small" @click="onCancel" v-if="replyTarget">&#x53D6;&#x6D88;&#x56DE;&#x590D;</el-button>
      <el-button type="primary" :loading="submitting" @click="onSubmit">&#x63D0;&#x4EA4;</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import type { CommentItem } from '@/types';

const props = defineProps<{
  modelValue: string;
  submitting?: boolean;
  replyTo?: CommentItem | null;
}>();

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void;
  (e: 'submit'): void;
  (e: 'cancel-reply'): void;
}>();

const localValue = ref(props.modelValue);

watch(
  () => props.modelValue,
  (next) => {
    localValue.value = next;
  }
);

watch(localValue, (value) => emit('update:modelValue', value));

const replyTarget = computed(() => props.replyTo ?? null);
const title = computed(() => (replyTarget.value ? '\u56DE\u590D\u8BC4\u8BBA' : '\u7559\u4E0B\u60A8\u7684\u58F0\u97F3'));

function onSubmit() {
  if (!localValue.value.trim()) {
    return;
  }
  emit('submit');
}

function onCancel() {
  emit('cancel-reply');
}
</script>

<style scoped>
.comment-editor {
  padding: 28px;
  margin-top: 32px;
  background: rgba(255, 255, 255, 0.94);
}

.comment-editor__header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.comment-editor__header h3 {
  margin: 0;
}

.comment-editor__reply {
  font-size: 0.85rem;
  color: var(--accent-color);
}

.comment-editor__actions {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
