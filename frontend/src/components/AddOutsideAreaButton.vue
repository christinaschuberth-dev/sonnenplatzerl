<script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import {useOutdoorAreaStore} from "@/stores/outdoorAreaStore.js";
  import { useUserStore } from "@/stores/user.js";


  const props = defineProps(['localeId', 'hasOutdoor', 'localeLat', 'localeLng']);
  const emit = defineEmits(['zoomTo']);
  const outdoorAreaStore = useOutdoorAreaStore();
  const router = useRouter();
  const showModal = ref(false);
  const userStore = useUserStore();

  function openModal() {
    if (userStore.jwt === null) {
      router.push({ name: 'login' });
      return;
    }
    showModal.value = true;
  }


  function goToMapPicker() {
    outdoorAreaStore.localeId = props.localeId;
    showModal.value = false;
    emit('zoomTo', { lat: props.localeLat, lng: props.localeLng });
    router.push({ path: '/map', query: { picker: true, mode: 'outdoor' } });
  }
</script>

<template>
  <button v-if="hasOutdoor" class="btn btn-primary" @click="openModal">
    Außenbereich einzeichnen
  </button>

  <Teleport to="body">
    <div v-if="showModal" class="modal-overlay">
      <div class="modal-content">
        <h5>Außenbereich hinzufügen</h5>
        <button class="btn btn-primary w-100 mb-2" @click="goToMapPicker">
          🗺️ Auf Karte auswählen
        </button>
        <button class="btn btn-primary w-100" @click="showModal = false">
          Abbrechen
        </button>
      </div>
    </div>
  </Teleport>
</template>

<style>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: white;
  border-radius: 12px;
  padding: 3rem;
  width: 90%;
  max-width: 400px;
}
</style>