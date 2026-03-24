import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard',
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard.vue'),
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/views/market.vue'),
  },
  {
    path: '/strategy',
    name: 'Strategy',
    component: () => import('@/views/strategy.vue'),
  },
  {
    path: '/simulation',
    name: 'Simulation',
    component: () => import('@/views/simulation.vue'),
  },
  {
    path: '/signal',
    name: 'Signal',
    component: () => import('@/views/signal.vue'),
  },
  {
    path: '/position',
    name: 'Position',
    component: () => import('@/views/position.vue'),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;