import { createApp } from 'vue';
import { createPinia } from 'pinia';

import App from './App.vue';
import router from './router';
import 'bootstrap/dist/css/bootstrap.min.css';
import '@/assets/main.css';
import {useUserStore} from "@/stores/user.js";

const app = createApp(App)

app.use(createPinia())
//before app is mounted check for a token in localStorage
const jwt = localStorage.getItem("jwt");
const userStore = useUserStore()
userStore.jwt = jwt;
app.use(router)

app.mount('#app')
