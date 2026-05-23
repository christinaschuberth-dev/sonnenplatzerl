<script setup>
  import router from "@/router/index.js";
  import {useUserStore} from "@/stores/user.js";

  const userStore = useUserStore();

  function logout() {
    userStore.logout();
    router.push('/map');
  }
</script>

<template>
  <button class="logout-btn btn btn-primary mb-3 w-20" @click="logout">
    <img
        src="@/assets/LogOutIcon.svg"
        @click="logout"
        alt="Symbol zum Ausloggen"
    >
  </button>
</template>

<style scoped>
  .logout-btn{
    top: 0.8rem;
    right: 0.8rem;
    width: 35px;
    height: 35px;
    border-radius: 50%;
    border: none;
    background-color: #515151;
    font-size: 2.5rem;
    font-weight: bold;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .logout-btn:hover {
    color: #FF6D00;
  }

</style>