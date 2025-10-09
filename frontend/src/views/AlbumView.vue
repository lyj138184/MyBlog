<template>
  <div class="album">
    <section class="album__hero" :style="heroStyle">
      <div class="album__overlay"></div>
      <div class="album__hero-content container">
        <h1>影像相册</h1>
        <p>光影与旅途的集合，用镜头装下所见的温柔时刻。</p>
      </div>
    </section>

    <div class="container album__body">
      <div class="album__filters glass-panel">
        <button
          v-for="album in albums"
          :key="album.id"
          type="button"
          class="album__filter"
          :class="{ 'album__filter--active': album.id === selectedAlbumId }"
          @click="selectAlbum(album.id)"
        >
          {{ album.title }}
          <span>{{ album.photoCount }}</span>
        </button>
      </div>

      <section class="album__grid" v-loading="loading">
        <el-empty v-if="!photos.length && !loading" description="这个相册还没有照片" />
        <div v-else class="album__masonry">
          <article v-for="photo in photos" :key="photo.id" class="album-card glass-panel">
            <el-image :src="photo.url" fit="cover" :preview-src-list="photoPreviewList" />
            <div class="album-card__info">
              <h3>{{ photo.title || '无题' }}</h3>
              <p>{{ formatDate(photo.takenAt || photo.createTime, 'YYYY 年 MM 月 DD 日') }}</p>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
// 相册视图：加载相册列表并以瀑布流展示照片。
import { computed, onMounted, ref } from 'vue';
import { fetchAlbums, fetchAlbumPhotos } from '@/api/albums';
import type { AlbumItem, PhotoItem } from '@/types';
import { formatDate } from '@/utils/format';

const albums = ref<AlbumItem[]>([]);
const photos = ref<PhotoItem[]>([]);
const selectedAlbumId = ref<number | null>(null);
const loading = ref(false);

const heroStyle = computed(() => {
  const album = albums.value.find((item) => item.id === selectedAlbumId.value) ?? albums.value[0];
  if (!album?.coverImage) return undefined;
  return {
    backgroundImage: `linear-gradient(180deg, rgba(15, 23, 42, 0.78), rgba(15, 23, 42, 0.35)), url(${album.coverImage})`,
  };
});

const photoPreviewList = computed(() => photos.value.map((item) => item.url));

// 拉取相册列表
const loadAlbums = async () => {
  const response = await fetchAlbums();
  const payload = (response.data ?? response) as AlbumItem[];
  albums.value = payload;
  if (!selectedAlbumId.value && payload.length) {
    selectedAlbumId.value = payload[0].id;
  }
};

// 拉取照片
const loadPhotos = async () => {
  if (!selectedAlbumId.value) {
    photos.value = [];
    return;
  }
  loading.value = true;
  try {
    const response = await fetchAlbumPhotos(selectedAlbumId.value);
    photos.value = (response.data ?? response) as PhotoItem[];
  } finally {
    loading.value = false;
  }
};

// 切换相册
const selectAlbum = async (albumId: number) => {
  if (albumId === selectedAlbumId.value) return;
  selectedAlbumId.value = albumId;
  await loadPhotos();
};

onMounted(async () => {
  await loadAlbums();
  await loadPhotos();
});
</script>

<style scoped>
.album {
  padding-bottom: 80px;
}

.album__hero {
  position: relative;
  min-height: 320px;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: flex-end;
  color: white;
}

.album__overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.75), rgba(15, 23, 42, 0));
}

.album__hero-content {
  position: relative;
  z-index: 1;
  padding: 48px 0 64px;
}

.album__hero-content h1 {
  margin: 0 0 12px;
  font-size: clamp(2.4rem, 6vw, 3.2rem);
}

.album__hero-content p {
  margin: 0;
  max-width: 540px;
  font-size: 1.05rem;
  line-height: 1.8;
}

.album__body {
  margin-top: -48px;
  position: relative;
  z-index: 2;
}

.album__filters {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  margin-bottom: 32px;
  border-radius: 26px;
}

.album__filter {
  border: 1px solid rgba(76, 201, 176, 0.24);
  border-radius: 999px;
  padding: 10px 18px;
  background: rgba(255, 255, 255, 0.72);
  color: var(--text-color-secondary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  transition: var(--transition-default);
}

.album__filter span {
  font-size: 0.8rem;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(76, 201, 176, 0.15);
  color: var(--accent-color);
}

.album__filter--active {
  background: linear-gradient(135deg, rgba(76, 201, 176, 0.95), rgba(125, 211, 252, 0.85));
  color: white;
  border-color: transparent;
}

.album__grid {
  position: relative;
}

.album__masonry {
  column-count: 1;
  column-gap: 24px;
}

@media (min-width: 900px) {
  .album__masonry {
    column-count: 2;
  }
}

@media (min-width: 1400px) {
  .album__masonry {
    column-count: 3;
  }
}

.album-card {
  display: inline-block;
  margin: 0 0 24px;
  border-radius: 28px;
  overflow: hidden;
  break-inside: avoid;
}

.album-card .el-image {
  width: 100%;
  min-height: 220px;
}

.album-card__info {
  padding: 18px 20px;
}

.album-card__info h3 {
  margin: 0 0 6px;
  font-size: 1.05rem;
}

.album-card__info p {
  margin: 0;
  font-size: 0.85rem;
  color: var(--text-color-secondary);
}
</style>
