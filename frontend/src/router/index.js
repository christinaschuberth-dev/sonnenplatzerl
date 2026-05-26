import { createRouter, createWebHistory } from 'vue-router';
import {useUserStore} from "@/stores/user.js";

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
    name: 'login',
    component: () => import('@/views/LoginRegisterView.vue'),
    props: true
  },
  {
    path: '/registerAccepted',
    component: () => import('@/views/RegisterAcceptedView.vue')
  },
  {
    path: '/favorites',
    name: 'lieblingsLokale',
    component: () => import('@/views/FavoritesView.vue'),
    meta: { requiresAuth: true }
  },
    {
    path: '/updateFavorites',
    name: 'updateLieblingsLokale',
    component: () => import('@/views/AddUpdateFavoritesView.vue')
    },
  {
    path: '/admin',
    name: 'admin',
    component: () => import('@/views/AdminView.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  routes,
  history: createWebHistory(import.meta.env.BASE_URL)
})

router.beforeEach((to) => {
  //declare store here -> since router and pinia will be installed at the same time
  const userStore = useUserStore();
  //if auth and login successful go to path
  if(to.meta.requiresAuth && userStore.jwt !== null) return true
  //is the user auth then go to page if not send to login
  else if(to.meta.requiresAuth && userStore.jwt === null) return {name: 'login'}
      //if nothing is required just go to path
  else return true
})

export default router