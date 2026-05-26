<script setup>

  import { useRouter } from 'vue-router';

  const router = useRouter();

  function goToMap() {
    router.push('/map');
  }

</script>

<template>
  <button class="nav-btn" @click="goToMap">
    <span class="material-symbols-rounded">arrow_back</span>
  </button>

</template>

<style scoped>
.nav-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border: none;
  border-radius: 50px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  width: 42px;
  height: 42px;
  cursor: pointer;
}

.nav-btn:hover {
  background-color: #f5f5f5;
}

.material-symbols-rounded {
  font-size: 20px;
  color: #292929;
}
</style>