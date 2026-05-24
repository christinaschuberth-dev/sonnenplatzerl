import { createApp } from 'vue';
import { createPinia } from 'pinia';
import axios from 'axios'

import App from './App.vue';
import router from './router';
import 'bootstrap/dist/css/bootstrap.min.css';
import '@/assets/main.css';
import {useUserStore} from "@/stores/user.js";

const app = createApp(App)

app.use(createPinia())
//before app is mounted check for a token in localStorage
const jwt = localStorage.getItem("jwt");
const role = localStorage.getItem("role");
const userStore = useUserStore()
userStore.jwt = jwt;
userStore.role = role;

app.use(router)

app.mount('#app')


//axios interceptor makes sure that jwt is included in the header in each axios request;
axios.interceptors.request.use(config => {
    const jwt = localStorage.getItem('jwt')
    if (jwt) {
        config.headers.Authorization = `Bearer ${jwt}`
    }
    return config
})

//axios interceptor checks all responses from backend
axios.interceptors.response.use(
    response => response,   //everything ok -> let through
    error => {              // if error -> do this

        //check if public endpoint
        const publicEndpoints = ['/api/locale', '/api/locale/outlines']
        const isPublic = publicEndpoints.some(endpoint =>
            error.config.url.includes(endpoint)
        )

        // log out if NOT public endpoint AND error 401 or 403
        if (!isPublic && (error.response?.status === 401 || error.response?.status === 403)) {
            const userStore = useUserStore()
            userStore.logout()  // delete JWT
            router.push('/userLogin')
        }
        return Promise.reject(error)
    }
)
