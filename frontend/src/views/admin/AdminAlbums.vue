<template>
  <div class="admin-section">
    <div class="admin-section__header">
      <div>
        <h3>相册管理</h3>
        <p class="admin-section__subtitle">创建主题相册、维护封面以及相片内容。</p>
      </div>
      <el-button type="primary" @click="openAlbumDialog()">新增相册</el-button>
    </div>

    <el-row :gutter="20">
      <el-col v-for="album in albums" :key="album.id" :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="album-card">
          <div class="album-card__cover">
            <img :src="album.coverImage || fallbackCover" :alt="album.title" />
            <el-tag v-if="!album.visible" class="album-card__badge" type="info" effect="dark">隐藏</el-tag>
          </div>
          <div class="album-card__content">
            <h4>{{ album.title }}</h4>
            <p class="album-card__description">{{ album.description || '暂无描述' }}</p>
            <ul class="album-card__meta">
              <li><strong>分类：</strong>{{ album.category || '未分类' }}</li>
              <li><strong>顺序：</strong>{{ album.displayOrder }}</li>
              <li><strong>照片数：</strong>{{ album.photoCount }}</li>
              <li><strong>创建时间：</strong>{{ formatDate(album.createTime) }}</li>
            </ul>
          </div>
          <div class="album-card__actions">
            <el-button size="small" @click="openPhotoDrawer(album)">管理照片</el-button>
            <el-button size="small" type="primary" @click="openAlbumDialog(album)">编辑</el-button>
            <el-popconfirm title="确认删除该相册及其照片？" @confirm="removeAlbum(album.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && !albums.length" description="还没有相册，创建一个吧～" />

    <el-dialog v-model="albumDialog.visible" :title="albumDialog.editingId ? '编辑相册' : '新增相册'" width="520px">
      <el-form :model="albumDialog.form" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="albumDialog.form.title" placeholder="请输入相册名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="albumDialog.form.description" type="textarea" :autosize="{ minRows: 2, maxRows: 4 }" />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-input v-model="albumDialog.form.coverImage" placeholder="https://example.com/cover.jpg" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="albumDialog.form.category" placeholder="如：旅行 / 生活" />
        </el-form-item>
        <el-form-item label="排序（数字越小越靠前）">
          <el-input-number v-model="albumDialog.form.displayOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-switch v-model="albumDialog.form.visible" active-text="前台可见" />
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="albumDialog.visible = false">取消</el-button>
          <el-button type="primary" :loading="albumDialog.loading" @click="submitAlbum">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <el-drawer
      v-model="photoDrawer.visible"
      :title="photoDrawer.album ? `管理 ${photoDrawer.album.title} 相片` : '管理照片'"
      size="50%"
    >
      <div class="photo-drawer__header">
        <el-button type="primary" @click="openPhotoDialog()">新增照片</el-button>
      </div>
      <el-table :data="photoDrawer.photos" v-loading="photoDrawer.loading" border>
        <el-table-column type="index" width="60" />
        <el-table-column label="图片" width="120">
          <template #default="{ row }">
            <el-image :src="row.url" fit="cover" :preview-src-list="[row.url]" class="photo-thumb" />
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="160" />
        <el-table-column label="描述" prop="description" min-width="200" show-overflow-tooltip />
        <el-table-column label="拍摄时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.takenAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="openPhotoDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该照片？" @confirm="removePhoto(row)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <el-dialog v-model="photoDialog.visible" :title="photoDialog.editingId ? '编辑照片' : '新增照片'" width="480px">
      <el-form :model="photoDialog.form" label-position="top">
        <el-form-item label="图片地址">
          <el-input v-model="photoDialog.form.url" placeholder="https://example.com/photo.jpg" />
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="photoDialog.form.title" placeholder="可选" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="photoDialog.form.description" type="textarea" :autosize="{ minRows: 2, maxRows: 4 }" />
        </el-form-item>
        <el-form-item label="拍摄时间">
          <el-date-picker
            v-model="photoDialog.form.takenAt"
            type="datetime"
            placeholder="选择时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="photoDialog.visible = false">取消</el-button>
          <el-button type="primary" :loading="photoDialog.loading" @click="submitPhoto">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import {
  fetchAdminAlbums,
  createAdminAlbum,
  updateAdminAlbum,
  deleteAdminAlbum,
  fetchAdminPhotos,
  createAdminPhoto,
  updateAdminPhoto,
  deleteAdminPhoto,
} from '@/api/albums';
import type { AlbumItem, AlbumPayload, PhotoItem, PhotoPayload } from '@/types';
import { formatDate } from '@/utils/format';
import { useMetaStore } from '@/store/meta';

const metaStore = useMetaStore();
const loading = ref(false);
const albums = ref<AlbumItem[]>([]);

const albumDialog = reactive({
  visible: false,
  loading: false,
  editingId: 0,
  form: {
    title: '',
    description: '',
    coverImage: '',
    category: '',
    displayOrder: 0,
    visible: true,
  } as AlbumPayload,
});

const photoDrawer = reactive({
  visible: false,
  album: null as AlbumItem | null,
  loading: false,
  photos: [] as PhotoItem[],
});

const photoDialog = reactive({
  visible: false,
  loading: false,
  editingId: 0,
  form: {
    albumId: 0,
    url: '',
    title: '',
    description: '',
    takenAt: '',
  } as PhotoPayload,
});

const fallbackCover = computed(
  () =>
    metaStore.siteInfo?.randomCovers?.[0] ||
    metaStore.siteInfo?.backgroundImage ||
    'https://file.poetize.cn/assets/album-life.jpg'
);

const adjustAlbumPhotoCount = (delta: number) => {
  if (!photoDrawer.album || !delta) return;
  const index = albums.value.findIndex((item) => item.id === photoDrawer.album?.id);
  if (index < 0) {
    return;
  }
  const nextCount = Math.max(0, (albums.value[index].photoCount || 0) + delta);
  const updatedAlbum = { ...albums.value[index], photoCount: nextCount };
  albums.value[index] = updatedAlbum;
  photoDrawer.album = updatedAlbum;
};

const resetAlbumForm = () => {
  albumDialog.editingId = 0;
  albumDialog.form = {
    title: '',
    description: '',
    coverImage: '',
    category: '',
    displayOrder: 0,
    visible: true,
  };
};

const openAlbumDialog = (album?: AlbumItem) => {
  if (album) {
    albumDialog.editingId = album.id;
    albumDialog.form = {
      title: album.title,
      description: album.description,
      coverImage: album.coverImage,
      category: album.category,
      displayOrder: album.displayOrder,
      visible: album.visible,
    };
  } else {
    resetAlbumForm();
  }
  albumDialog.visible = true;
};

const loadAlbums = async () => {
  loading.value = true;
  try {
    const response = await fetchAdminAlbums();
    albums.value = (response.data ?? response) as AlbumItem[];
  } catch {
    ElMessage.error('加载相册失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

const submitAlbum = async () => {
  if (!albumDialog.form.title.trim()) {
    ElMessage.warning('相册标题不能为空');
    return;
  }
  albumDialog.loading = true;
  try {
    let response;
    if (albumDialog.editingId) {
      response = await updateAdminAlbum(albumDialog.editingId, albumDialog.form);
    } else {
      response = await createAdminAlbum(albumDialog.form);
    }
    const saved = (response.data ?? response) as AlbumItem;
    if (albumDialog.editingId) {
      const index = albums.value.findIndex((item) => item.id === saved.id);
      if (index >= 0) {
        albums.value[index] = saved;
      }
      ElMessage.success('相册已更新');
    } else {
      albums.value.unshift(saved);
      ElMessage.success('相册已创建');
    }
    albumDialog.visible = false;
  } catch {
    ElMessage.error('保存相册失败');
  } finally {
    albumDialog.loading = false;
  }
};

const removeAlbum = async (id: number) => {
  try {
    await deleteAdminAlbum(id);
    albums.value = albums.value.filter((item) => item.id !== id);
    ElMessage.success('相册已删除');
  } catch {
    ElMessage.error('删除相册失败');
  }
};

const openPhotoDrawer = async (album: AlbumItem) => {
  photoDrawer.visible = true;
  photoDrawer.album = album;
  photoDrawer.loading = true;
  try {
    const response = await fetchAdminPhotos(album.id);
    photoDrawer.photos = (response.data ?? response) as PhotoItem[];
  } catch {
    ElMessage.error('加载照片失败');
  } finally {
    photoDrawer.loading = false;
  }
};

const openPhotoDialog = (photo?: PhotoItem) => {
  if (!photoDrawer.album) {
    return;
  }
  photoDialog.form = {
    albumId: photoDrawer.album.id,
    url: photo?.url || '',
    title: photo?.title || '',
    description: photo?.description || '',
    takenAt: photo?.takenAt || '',
  };
  photoDialog.editingId = photo ? photo.id : 0;
  photoDialog.visible = true;
};

const submitPhoto = async () => {
  if (!photoDialog.form.url.trim()) {
    ElMessage.warning('请填写图片地址');
    return;
  }
  photoDialog.loading = true;
  try {
    let response;
    if (photoDialog.editingId) {
      response = await updateAdminPhoto(photoDialog.editingId, photoDialog.form);
    } else {
      response = await createAdminPhoto(photoDialog.form.albumId, photoDialog.form);
    }
    const saved = (response.data ?? response) as PhotoItem;
    if (photoDialog.editingId) {
      const index = photoDrawer.photos.findIndex((item) => item.id === saved.id);
      if (index >= 0) {
        photoDrawer.photos[index] = saved;
      }
      ElMessage.success('照片已更新');
    } else {
      photoDrawer.photos.unshift(saved);
      adjustAlbumPhotoCount(1);
      ElMessage.success('照片已添加');
    }
    photoDialog.visible = false;
  } catch {
    ElMessage.error('保存照片失败');
  } finally {
    photoDialog.loading = false;
  }
};

const removePhoto = async (photo: PhotoItem) => {
  try {
    await deleteAdminPhoto(photo.id);
    photoDrawer.photos = photoDrawer.photos.filter((item) => item.id !== photo.id);
    adjustAlbumPhotoCount(-1);
    ElMessage.success('已删除照片');
  } catch {
    ElMessage.error('删除照片失败');
  }
};

onMounted(() => {
  loadAlbums();
});
</script>

<style scoped>
.admin-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.admin-section__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.admin-section__subtitle {
  margin: 4px 0 0;
  color: var(--text-color-secondary);
}

.album-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 18px;
}

.album-card__cover {
  position: relative;
  height: 180px;
  border-radius: 14px;
  overflow: hidden;
}

.album-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.album-card__badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.album-card__content {
  padding: 16px 4px 0;
}

.album-card__content h4 {
  margin: 0 0 8px;
  font-size: 1.1rem;
}

.album-card__description {
  margin: 0 0 12px;
  min-height: 44px;
  color: var(--text-color-secondary);
}

.album-card__meta {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 6px;
  font-size: 0.9rem;
}

.album-card__actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 16px;
}

.photo-drawer__header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.photo-thumb {
  width: 96px;
  height: 68px;
  border-radius: 12px;
}
</style>
