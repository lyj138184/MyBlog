<template>
  <div class="treasure">
    <section class="treasure__hero" :style="heroStyle">
      <div class="treasure__overlay"></div>
      <div class="container treasure__hero-content">
        <span class="treasure__badge">POETIZE TOOLKIT</span>
        <h1>百宝箱</h1>
        <p>灵感小物、效率工具与配色素材，这里收藏着 Sara 日常创作的全部秘密。</p>
        <el-button type="primary" round @click="goGuestbook">告诉 Sara 你想收藏什么</el-button>
      </div>
    </section>

    <div class="container treasure__body">
      <section v-for="section in sections" :key="section.id" class="treasure__section">
        <header class="treasure__section-header">
          <h2>{{ section.title }}</h2>
          <p>{{ section.subtitle }}</p>
        </header>
        <div class="treasure__grid">
          <article
            v-for="card in section.cards"
            :key="card.title"
            class="treasure-card"
            :class="{ 'treasure-card--highlight': card.highlight }"
          >
            <div class="treasure-card__icon">{{ card.icon }}</div>
            <div class="treasure-card__content">
              <h3>{{ card.title }}</h3>
              <p>{{ card.description }}</p>
            </div>
            <div class="treasure-card__actions">
              <el-tag v-if="card.tag" size="small" effect="dark">{{ card.tag }}</el-tag>
              <el-button
                v-if="card.link"
                type="primary"
                round
                size="small"
                @click="openLink(card.link)"
              >
                立即前往
              </el-button>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useMetaStore } from '@/store/meta';

interface TreasureCard {
  title: string;
  description: string;
  icon: string;
  link?: string;
  tag?: string;
  highlight?: boolean;
}

interface TreasureSection {
  id: string;
  title: string;
  subtitle: string;
  cards: TreasureCard[];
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
    metaStore.siteInfo?.backgroundImage || metaStore.siteInfo?.randomCovers?.[0];
  if (!background) return undefined;
  return {
    backgroundImage: `linear-gradient(180deg, rgba(15, 23, 42, 0.8), rgba(15, 23, 42, 0.35)), url(${background})`,
  };
});

const sections = computed<TreasureSection[]>(() => {
  const extra = (metaStore.siteInfo?.extra as Record<string, unknown> | undefined)?.treasure;
  if (Array.isArray(extra)) {
    return extra as TreasureSection[];
  }
  return [
    {
      id: 'tools',
      title: '效率工具屋',
      subtitle: '写作、排版与时间管理，是 Sara 保持灵感持续输出的秘密武器。',
      cards: [
        {
          title: 'Notion 创作模板',
          description: '提前设定段落结构与灵感标签，落笔时只专注内容表达。',
          icon: '🗂️',
          link: 'https://www.notion.so',
          tag: '日更必备',
          highlight: true,
        },
        {
          title: 'Ray.so 代码配色',
          description: '快速生成高颜值代码卡片，适合文章插图或社交平台分享。',
          icon: '💡',
          link: 'https://ray.so',
          tag: '灵感分享',
        },
        {
          title: 'Focus To-Do',
          description: '番茄钟 + 待办列表的结合，让写作、剪辑不再拖延。',
          icon: '⏱️',
          link: 'https://www.focustodo.cn/',
        },
      ],
    },
    {
      id: 'assets',
      title: '灵感素材库',
      subtitle: '壁纸、配色与插画素材，让内容和界面都保持诗意质感。',
      cards: [
        {
          title: '海报调色板',
          description: '以雾霾蓝与暖茶色为基础的 POETIZE 配色，下载即可复用。',
          icon: '🎨',
          link: 'https://colorhunt.co/',
          tag: '配色收藏',
        },
        {
          title: '自制壁纸包',
          description: '精选旅拍与散步日常，支持移动端与桌面端分辨率。',
          icon: '🖼️',
          link: 'https://drive.google.com/',
        },
        {
          title: 'Lo-Fi 循环歌单',
          description: '写文、剪辑首选的白噪音播放单，让注意力沉浸在当下。',
          icon: '🎧',
          link: 'https://open.spotify.com/',
        },
      ],
    },
    {
      id: 'community',
      title: '社群指南',
      subtitle: '想和 Sara 同频交流？这些社群与栏目欢迎你常来做客。',
      cards: [
        {
          title: '每周灵感信件',
          description: '订阅式周报，分享站长最近的摄影、读书与音乐片段。',
          icon: '📮',
          link: '/contact',
          tag: '订阅更新',
        },
        {
          title: '朋友圈 / 留言墙',
          description: '和更多旅人交换灵感，用弹幕写下一句温柔的留言。',
          icon: '💬',
          link: '/guestbook',
          highlight: true,
        },
        {
          title: '前端重构系列',
          description: '记录从 Figma 到代码的全过程，适合想提升审美的工程师。',
          icon: '🛠️',
          link: '/archives',
        },
      ],
    },
  ];
});

const goGuestbook = () => {
  router.push('/guestbook');
};

const openLink = (link: string) => {
  if (link.startsWith('http')) {
    window.open(link, '_blank');
  } else {
    router.push(link);
  }
};
</script>

<style scoped>
.treasure {
  padding-bottom: 96px;
}

.treasure__hero {
  position: relative;
  min-height: 320px;
  background-size: cover;
  background-position: center;
  color: #fff;
  display: flex;
  align-items: flex-end;
}

.treasure__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.82), rgba(15, 23, 42, 0.35));
}

.treasure__hero-content {
  position: relative;
  z-index: 1;
  padding: 64px 0 56px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  max-width: 720px;
}

.treasure__badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.2);
  letter-spacing: 2px;
  font-size: 0.85rem;
}

.treasure__hero-content h1 {
  margin: 0;
  font-size: clamp(2.6rem, 6vw, 3.6rem);
  letter-spacing: 1px;
}

.treasure__hero-content p {
  margin: 0;
  font-size: 1.05rem;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.86);
}

.treasure__body {
  margin-top: -48px;
  display: flex;
  flex-direction: column;
  gap: 48px;
  position: relative;
  z-index: 2;
}

.treasure__section {
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(16px);
  border-radius: 32px;
  padding: 36px 40px;
  border: 1px solid rgba(255, 255, 255, 0.55);
  box-shadow: var(--glass-shadow-soft);
}

.treasure__section-header {
  margin-bottom: 24px;
}

.treasure__section-header h2 {
  margin: 0 0 8px;
  font-size: 1.8rem;
}

.treasure__section-header p {
  margin: 0;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.treasure__grid {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
}

.treasure-card {
  position: relative;
  padding: 24px 22px;
  border-radius: 24px;
  border: 1px solid rgba(15, 23, 42, 0.05);
  background: rgba(255, 255, 255, 0.72);
  display: flex;
  flex-direction: column;
  gap: 16px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.treasure-card--highlight {
  background: linear-gradient(145deg, rgba(76, 201, 176, 0.18), rgba(125, 211, 252, 0.22));
  border-color: rgba(76, 201, 176, 0.32);
}

.treasure-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 22px 38px rgba(45, 130, 175, 0.18);
}

.treasure-card__icon {
  font-size: 1.8rem;
}

.treasure-card__content h3 {
  margin: 0 0 6px;
  font-size: 1.2rem;
}

.treasure-card__content p {
  margin: 0;
  color: var(--text-color-secondary);
  line-height: 1.6;
}

.treasure-card__actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

@media (max-width: 768px) {
  .treasure__section {
    padding: 28px 24px;
  }
}
</style>
