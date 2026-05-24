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

</style>