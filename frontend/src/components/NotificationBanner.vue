<script setup>
  import { useNotificationStore } from '@/stores/notificationStore.js'

  const notificationStore = useNotificationStore();
</script>

<template>
  <div
      v-if="notificationStore.message"
      class="notification-banner"
      :class="notificationStore.type">
    {{ notificationStore.message }}
  </div>
</template>

<style scoped>
  .notification-banner {
    position: fixed;
    bottom: 20px;
    left: 50%;
    transform: translateX(-50%);
    padding: 1rem 2rem;
    border-radius: 12px;
    color: white;
    z-index: 9999;
    text-align: center;
    max-width: 80%;
  }

  .success { background-color: #4CAF50; }
  .error { background-color: #f44336; }
  .info { background-color: #515151; }
</style>