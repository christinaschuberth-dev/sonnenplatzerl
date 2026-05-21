<script setup>
import LoginForm from "@/components/LoginForm.vue";
import RegisterForm from "@/components/RegisterForm.vue";
import { ref } from 'vue';

const isLogin = ref(true);


</script>


<template>
  <div class="d-flex flex-column align-items-center px-5 bg-container py-5 container-width">
    <div class="text-center  pb-2">
      <img src="@/assets/sonnenplatzerlLogo.jpg" class="rounded-circle border-0 img-thumbnail w-25" alt="...">
    </div>
      <h3 class="text-center mb-2">Willkommen bei SonnenPlatzerl</h3>

    <p class="text-center">melde dich an um eigene Listen zu erstellen und Pins festzulegen</p>

    <div class="d-flex  align-items-center w-100 justify-content-around  rounded position-relative bg-slider-div tab-container mt-4">
      <button @click="isLogin = !isLogin" type="button" class=" w-50 position-absolute slider-button h-auto text-white " :class="{ 'moved': !isLogin }">{{ isLogin ? 'Login' : 'Register' }}</button>
      <div class="d-flex align-items-center w-100 justify-content-center h-100 w-100 text-black-50" @click="isLogin = true"><span>Login</span></div>
      <div class="d-flex align-items-center w-100 justify-content-center h-100 w-100 text-black-50 " @click="isLogin = false"><span>Register</span></div>
    </div>
    <div>
      <div v-show="isLogin">
        <LoginForm />
      </div>
      <div v-show="!isLogin">
        <RegisterForm/>
      </div>


    </div>
  </div>
</template>

<style scoped>

.slider-button {
  background-color: rgb(255, 109, 0);
  padding:0.375rem 0.75rem ;
  border: none;
  border-radius: 5px;
  transition: left 0.3s ease;
  left: 0.5%;
}

.slider-button.moved {
  left: 49.5%;
}

.tab-container{
  height: 45px;
}

.bg-container{
  background-color: #ffffff;
}

.bg-slider-div{
  background-color: rgba(255, 255, 255, 0);
  border: solid 1px rgb(255, 109, 0);
}

.container-width{
  width: 400px;
}

</style>

