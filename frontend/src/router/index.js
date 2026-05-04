import { createRouter, createWebHistory } from 'vue-router';
import HomeView from '@/views/HomeView.vue';

const routes = [

  {
    path: '/',
    component: HomeView
  },
  {
    path: '/userLogin',
    component: () => import('@/views/LoginRegisterView.vue'),
    props: true
  },
  {
    path: '/registerAccepted',
    component: () => import('@/views/RegisterAcceptedView.vue')
  }
]

const router = createRouter({
  routes,
  history: createWebHistory(import.meta.env.BASE_URL),
})

export default router