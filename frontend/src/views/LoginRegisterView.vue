<script setup>
import UserInterface from '@/components/UserInterface.vue';

</script>

<template>
  <div class="login-wrapper">
    <div class="d-flex flex-column align-items-center px-5 bg-container py-5 container-width">
      <UserInterface/>
    </div>
  </div>

</template>
<style scoped>

.login-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
}

</style>