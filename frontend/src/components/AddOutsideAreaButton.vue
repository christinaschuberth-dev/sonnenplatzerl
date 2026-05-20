<script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import {useOutdoorAreaStore} from "@/stores/outdoorAreaStore.js";

  const props = defineProps(['localeId']);
  const outdoorAreaStore = useOutdoorAreaStore();
  const router = useRouter();
  const showModal = ref(false);

  function goToMapPicker() {
    outdoorAreaStore.localeId = props.localeId;
    showModal.value = false;
    router.push({ path: '/map', query: { picker: true, mode: 'outdoor' } });
  }
</script>

<template>
  <button class="btn btn-primary" @click="showModal = true">
    Außenbereich einzeichnen
  </button>

  <div v-if="showModal" class="modal-overlay">
    <div class="modal-content">
      <h5>Außenbereich hinzufügen</h5>

      <button class="btn btn-primary w-100 mb-2" @click="goToMapPicker">
        🗺️ Auf Karte auswählen
      </button>

      <button class="btn btn-secondary w-100" @click="showModal = false">
        Abbrechen
      </button>
    </div>
  </div>
</template>

<style scoped>
  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    z-index: 1000;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .modal-content {
    background: white;
    border-radius: 12px;
    padding: 1.5rem;
    width: 90%;
    max-width: 400px;
  }
</style>