import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';
import { useUserStore } from '@/store/user';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/HomeView.vue'),
  },
  {
    path: '/article/:id',
    name: 'article-detail',
    component: () => import('@/views/ArticleDetailView.vue'),
    props: true,
  },
  {
    path: '/micro',
    name: 'micro',
    component: () => import('@/views/MicroBlogView.vue'),
  },
  {
    path: '/categories',
    name: 'categories',
    component: () => import('@/views/CategoryView.vue'),
  },
  {
    path: '/tags',
    name: 'tags',
    component: () => import('@/views/TagView.vue'),
  },
  {
    path: '/archives',
    name: 'archives',
    component: () => import('@/views/ArchiveView.vue'),
  },
  {
    path: '/albums',
    name: 'albums',
    component: () => import('@/views/AlbumView.vue'),
  },
  {
    path: '/treasure',
    name: 'treasure',
    component: () => import('@/views/TreasureView.vue'),
  },
  {
    path: '/guestbook',
    name: 'guestbook',
    component: () => import('@/views/GuestbookView.vue'),
  },
  {
    path: '/contact',
    name: 'contact',
    component: () => import('@/views/ContactView.vue'),
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@/views/AboutView.vue'),
  },
  {
    path: '/search',
    name: 'search',
    component: () => import('@/views/SearchView.vue'),
  },
  {
    path: '/admin',
    name: 'admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'admin-dashboard',
        component: () => import('@/views/admin/AdminDashboard.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'articles',
        name: 'admin-articles',
        component: () => import('@/views/admin/AdminArticles.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('@/views/admin/AdminCategories.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'tags',
        name: 'admin-tags',
        component: () => import('@/views/admin/AdminTags.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'comments',
        name: 'admin-comments',
        component: () => import('@/views/admin/AdminComments.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'micro-posts',
        name: 'admin-micro-posts',
        component: () => import('@/views/admin/AdminMicroPosts.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'albums',
        name: 'admin-albums',
        component: () => import('@/views/admin/AdminAlbums.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'friend-links',
        name: 'admin-friend-links',
        component: () => import('@/views/admin/AdminFriendLinks.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'guestbook',
        name: 'admin-guestbook',
        component: () => import('@/views/admin/AdminGuestbook.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'media',
        name: 'admin-media',
        component: () => import('@/views/admin/AdminMedia.vue'),
        meta: { requiresAuth: true },
      },
      {
        path: 'site',
        name: 'admin-site-settings',
        component: () => import('@/views/admin/AdminSiteSettings.vue'),
        meta: { requiresAuth: true },
      },
    ],
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
  },
  {
    path: '/admin/login',
    redirect: { name: 'login' },
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, _, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }
    if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth',
      };
    }
    return { top: 0, behavior: 'smooth' };
  },
});

router.beforeEach((to, _from, next) => {
  const requiresAuth = to.matched.some((record) => record.meta?.requiresAuth);
  const userStore = useUserStore();

  if (requiresAuth) {
    if (userStore.isTokenValid()) {
      return next();
    }
    userStore.logout();
    return next({ name: 'login', query: { redirect: to.fullPath } });
  }

  if ((to.name === 'login' || to.name === 'register') && userStore.isTokenValid()) {
    return next({ name: 'home' });
  }

  next();
});

export default router;
