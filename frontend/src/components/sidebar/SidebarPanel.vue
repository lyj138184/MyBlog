<template>
  <section class="sidebar-panel card">
    <header class="sidebar-panel__header" v-if="title || $slots.actions">
      <h3 v-if="title">{{ title }}</h3>
      <div v-if="$slots.actions" class="sidebar-panel__actions">
        <slot name="actions" />
      </div>
    </header>
    <div class="sidebar-panel__body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  title?: string;
}>();
</script>

<style scoped>
.sidebar-panel {
  padding: 20px 22px;
  margin-bottom: 24px;
  backdrop-filter: blur(16px);
}

.sidebar-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.sidebar-panel__header h3 {
  margin: 0;
  font-size: 1.05rem;
  color: var(--text-color-primary);
}

.sidebar-panel__actions {
  font-size: 0.85rem;
  color: var(--accent-color);
  cursor: pointer;
  transition: var(--transition-default);
}

.sidebar-panel__actions:hover {
  transform: translateX(2px);
}
</style>
