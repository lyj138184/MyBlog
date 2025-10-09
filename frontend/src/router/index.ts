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
        path: 'friend-links',
        name: 'admin-friend-links',
        component: () => import('@/views/admin/AdminFriendLinks.vue'),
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
    path: '/admin/login',
    name: 'admin-login',
    component: () => import('@/views/admin/AdminLogin.vue'),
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
    return next({ name: 'admin-login', query: { redirect: to.fullPath } });
  }

  if (to.name === 'admin-login' && userStore.isTokenValid()) {
    return next({ name: 'admin-dashboard' });
  }

  next();
});

export default router;
