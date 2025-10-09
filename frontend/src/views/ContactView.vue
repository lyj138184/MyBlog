<template>
  <div class="contact">
    <section class="contact__hero" :style="heroStyle">
      <div class="contact__overlay"></div>
      <div class="container contact__hero-content">
        <span class="contact__badge">Connect With Sara</span>
        <h1>联系我</h1>
        <p>合作、友链或分享灵感，都可以通过下列方式找到我。期待你的来信。</p>
        <el-button type="primary" round @click="goGuestbook">直接留言</el-button>
      </div>
    </section>

    <div class="container contact__body">
      <section class="contact__grid">
        <article v-for="item in contacts" :key="item.label" class="contact-card">
          <div class="contact-card__icon">{{ item.icon }}</div>
          <div class="contact-card__content">
            <h3>{{ item.label }}</h3>
            <p>{{ item.description }}</p>
            <a
              v-if="item.href"
              :href="item.href"
              :target="item.external ? '_blank' : undefined"
              rel="noopener"
            >
              {{ item.value }}
            </a>
            <span v-else>{{ item.value }}</span>
          </div>
          <el-tag v-if="item.tag" size="small">{{ item.tag }}</el-tag>
        </article>
      </section>
      <section v-if="extras.length" class="contact__extra glass-panel">
        <header>
          <h2>特别说明</h2>
          <p>这些信息来自站点后台设置，可帮助你更好地了解合作形式。</p>
        </header>
        <ul>
          <li v-for="extra in extras" :key="extra">
            <el-icon><Document /></el-icon>
            <span>{{ extra }}</span>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Document } from '@element-plus/icons-vue';
import { useMetaStore } from '@/store/meta';

interface ContactItem {
  label: string;
  value: string;
  description: string;
  icon: string;
  href?: string;
  external?: boolean;
  tag?: string;
}

const router = useRouter();
const metaStore = useMetaStore();

onMounted(() => {
  if (!metaStore.initialized) {
    metaStore.loadMeta().catch(() => undefined);
  }
});

const heroStyle = computed(() => {
  const background =
    metaStore.siteInfo?.backgroundImage || metaStore.siteInfo?.randomCovers?.[1];
  if (!background) return undefined;
  return {
    backgroundImage: `linear-gradient(160deg, rgba(15, 23, 42, 0.78), rgba(15, 23, 42, 0.38)), url(${background})`,
  };
});

const contacts = computed<ContactItem[]>(() => {
  const extra = (metaStore.siteInfo?.extra as Record<string, unknown> | undefined)?.contact;
  if (Array.isArray(extra)) {
    return extra as ContactItem[];
  }
  const email = metaStore.siteInfo?.email || 'hello@poetize.cn';
  return [
    {
      label: '商务合作',
      value: email,
      description: '产品体验、内容创作或品牌合作，请附上需求与时间规划。',
      icon: '✉️',
      href: `mailto:${email}`,
      tag: '邮箱',
    },
    {
      label: '微博',
      value: '@Sara',
      description: '日常碎碎念与摄影记录，欢迎互相关注与私信。',
      icon: '📸',
      href: 'https://weibo.com',
      external: true,
    },
    {
      label: 'GitHub',
      value: 'github.com/sara',
      description: '开源项目与代码片段集中地，一起写出更优雅的界面。',
      icon: '💻',
      href: 'https://github.com',
      external: true,
    },
    {
      label: 'Newsletter',
      value: '订阅周刊',
      description: '每周一次的灵感信件，第一时间获取新文章与资源。',
      icon: '📰',
      href: '/treasure',
      external: false,
      tag: '站内',
    },
  ];
});

const extras = computed<string[]>(() => {
  const raw = (metaStore.siteInfo?.extra as Record<string, unknown> | undefined)?.contactNotes;
  if (Array.isArray(raw)) {
    return raw as string[];
  }
  return [
    '提交友链申请时，请附上贵站名称、Logo 和描述。',
    '若 48 小时内未回复，可通过微博私信再次提醒。',
  ];
});

const goGuestbook = () => {
  router.push('/guestbook');
};
</script>

<style scoped>
.contact {
  padding-bottom: 96px;
}

.contact__hero {
  position: relative;
  min-height: 300px;
  background-size: cover;
  background-position: center;
  color: #fff;
  display: flex;
  align-items: flex-end;
}

.contact__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.88), rgba(15, 23, 42, 0.35));
}

.contact__hero-content {
  position: relative;
  z-index: 1;
  padding: 64px 0 52px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  max-width: 640px;
}

.contact__badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.22);
  letter-spacing: 1px;
  font-size: 0.85rem;
}

.contact__hero-content h1 {
  margin: 0;
  font-size: clamp(2.4rem, 5vw, 3.4rem);
}

.contact__hero-content p {
  margin: 0;
  font-size: 1.05rem;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.86);
}

.contact__body {
  margin-top: -48px;
  display: grid;
  gap: 32px;
  position: relative;
  z-index: 2;
}

.contact__grid {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
}

.contact-card {
  position: relative;
  padding: 24px 22px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(255, 255, 255, 0.45);
  box-shadow: var(--glass-shadow-soft);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-card__icon {
  font-size: 1.8rem;
}

.contact-card__content h3 {
  margin: 0 0 6px;
  font-size: 1.2rem;
}

.contact-card__content p {
  margin: 0 0 8px;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.contact-card__content a {
  color: var(--accent-color);
  font-weight: 600;
}

.contact__extra {
  padding: 28px;
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.45);
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.contact__extra header h2 {
  margin: 0 0 6px;
}

.contact__extra header p {
  margin: 0;
  color: var(--text-color-secondary);
}

.contact__extra ul {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 12px;
}

.contact__extra li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.6);
}

@media (max-width: 768px) {
  .contact__hero-content {
    padding-bottom: 40px;
  }
}
</style>
