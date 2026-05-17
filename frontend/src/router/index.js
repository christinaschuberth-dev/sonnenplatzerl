import { createRouter, createWebHistory } from 'vue-router';
import HomeView from '@/views/HomeView.vue';

const routes = [
  {
    path: '/',
    redirect: '/map'
  },
  {
    path: '/map',
    component: () => import('@/views/MapView.vue')
  },
  {
    path: '/userLogin',
    component: () => import('@/views/LoginRegisterView.vue'),
    props: true
  },
  {
    path: '/registerAccepted',
    component: () => import('@/views/RegisterAcceptedView.vue')
  },
  {
    path: '/favorites',
    component: () => import('@/views/FavoritesView.vue')
  },
  {
    path: '/updateFavorites',
    component: () => import('@/views/AddUpdateFavoritesView.vue')
  }
]

const router = createRouter({
  routes,
  history: createWebHistory(import.meta.env.BASE_URL)
})

export default router