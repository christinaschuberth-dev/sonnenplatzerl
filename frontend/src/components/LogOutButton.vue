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
  <button class="nav-btn" @click="logout">
    <span class="material-symbols-rounded">logout</span>
    Abmelden
  </button>
</template>

<style scoped>
.nav-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: white;
  border: none;
  border-radius: 50px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  padding: 0.6rem 1.2rem;
  height: 42px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #292929;
}

.nav-btn:hover {
  background-color: #f5f5f5;
}

.material-symbols-rounded {
  font-size: 20px;
  color: #292929;
}
</style>