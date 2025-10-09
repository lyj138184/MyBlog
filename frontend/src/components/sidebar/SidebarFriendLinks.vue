<template>
  <SidebarPanel title="&#x53CB;&#x60C5;&#x94FE;&#x63A5;">
    <ul class="friend-links">
      <li v-for="link in links" :key="link.id">
        <a :href="link.siteUrl" target="_blank" rel="noopener">
          <img v-if="link.avatarUrl" :src="link.avatarUrl" :alt="link.siteName" />
          <div class="friend-links__info">
            <span>{{ link.siteName }}</span>
            <p>{{ link.description || '&#x6682;&#x65E0;&#x7B80;&#x4ECB;' }}</p>
          </div>
        </a>
      </li>
      <li v-if="!links.length" class="friend-links__empty">&#x6682;&#x65E0;&#x94FE;&#x63A5;&#x6570;&#x636E;</li>
    </ul>
  </SidebarPanel>
</template>

<script setup lang="ts">
import type { FriendLink } from '@/types';
import SidebarPanel from './SidebarPanel.vue';

defineProps<{
  links: FriendLink[];
}>();
</script>

<style scoped>
.friend-links {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.friend-links li a {
  display: grid;
  grid-template-columns: 48px 1fr;
  gap: 12px;
  align-items: center;
  color: var(--text-color-primary);
  transition: var(--transition-default);
}

.friend-links li a:hover {
  transform: translateX(4px);
  color: var(--accent-color);
}

.friend-links img {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  object-fit: cover;
  box-shadow: 0 12px 24px rgba(52, 84, 108, 0.15);
}

.friend-links__info span {
  font-weight: 600;
}

.friend-links__info p {
  margin: 4px 0 0;
  font-size: 0.8rem;
  color: var(--text-color-secondary);
}

.friend-links__empty {
  text-align: center;
  color: rgba(95, 108, 123, 0.6);
}
</style>
