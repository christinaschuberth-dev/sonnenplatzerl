import { createRouter, createWebHistory } from 'vue-router';
import HomeView from '@/views/HomeView.vue';

const routes = [

  {
    path: '/',
    component: HomeView
  },
  {
    path: '/login',
    component: () => import('@/views/LoginView.vue')
  }
]

const router = createRouter({
  routes,
  history: createWebHistory(import.meta.env.BASE_URL),
})

export default router