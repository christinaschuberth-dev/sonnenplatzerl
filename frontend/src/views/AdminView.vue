<script setup>
  import { onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { usePendingOutlineStore } from '@/stores/pendingOutlineStore.js'

  const router = useRouter();
  const pendingOutlineStore = usePendingOutlineStore();

  onMounted(async () => {
    await pendingOutlineStore.getPendingOutlines();
  })

  function viewOutline(index) {
    pendingOutlineStore.setCurrentIndex(index);
    router.push({ path: '/map', query: { mode: 'adminReview' } });
  }
</script>

<template>
  <div class="container mt-4">
    <h2>Pending Außenbereiche</h2>

    <div v-if="pendingOutlineStore.pendingOutlines.length === 0">
      Keine pending Außenbereiche vorhanden. 🎉
    </div>

    <div
        v-for="(outline, index) in pendingOutlineStore.pendingOutlines"
        :key="outline.id"
        class="card mb-3">
      <div class="card-body">
        <h5 class="card-title">{{ outline.localeName }}</h5>
        <p class="text-muted">Lokal ID: {{ outline.localeId }}</p>
        <button class="btn btn-primary" @click="viewOutline(index)">
          🗺️ Ansehen
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
  .container {
    max-width: 480px;
    width: calc(100% - 32px);
    margin: 1.5rem auto 0;
    padding: 1.5rem 1rem;
    background-color: rgba(194, 194, 194, 0.89);
    border-radius: 15px;
    box-sizing: border-box;


  }

  h2 {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 1.25rem;
  }

  .card {
    background: #ffffff;
    border: none;
    border-radius: 16px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
    margin-bottom: 0.75rem;
  }

  .card-body {
    padding: 1rem 1rem;
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 4px;
  }

  .text-muted {
    font-size: 13px;
    color: #888888;
    margin-bottom: 0.85rem;
  }

  .btn-primary {
    background-color: #f47b20;
    border-color: #f47b20;
    border-radius: 10px;
    padding: 9px 18px;
    font-size: 14px;
    font-weight: 500;
    color: #ffffff;
  }

  .btn-primary:hover,
  .btn-primary:focus {
    background-color: #d96a10;
    border-color: #d96a10;
    box-shadow: none;
  }

</style>