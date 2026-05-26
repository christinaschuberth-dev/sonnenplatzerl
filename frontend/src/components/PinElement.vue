<script setup>
import GoogleMapsButton from "@/components/GoogleMapsButton.vue";
import {useWeatherStore} from "@/stores/weatherStore.js";
import SunStatusIcon from "@/components/SunStatusIcon.vue";
import {useFavoritesStore} from "@/stores/favoritesStore.js";
import { useNewPinStore } from '@/stores/newPinStore.js'
import { useRouter } from 'vue-router'
import {getCategoryName} from "@/utils/categoryHelper.js";

const props = defineProps(['item']);
const weatherStore = useWeatherStore();
const favoritesStore = useFavoritesStore();
const newPinStore = useNewPinStore();
const router = useRouter();

function editPin() {
  newPinStore.name = props.item.pinName;
  newPinStore.category = props.item.pinCategory;
  newPinStore.coordinates = `${props.item.lat}, ${props.item.lng}`;
  newPinStore.pinId = props.item.pinId;
  router.push('/updateFavorites');
}

async function deletePin(pinId) {
  await favoritesStore.deletePin(pinId);
}
</script>

<template>
  <div class="card-element">
    <div class="card-body">
      <h5 class="card-title">{{ item.pinName }}</h5>
      <p class="card-text">
        <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
        {{ getCategoryName(item.pinCategory) }}
      </p>
      <div class="card-actions">
        <button class="btn-icon" @click="deletePin(item.pinId)" title="Pin löschen">
          <img src="@/assets/deleteIcon.svg" alt="Mülleimer-Symbol">
        </button>
        <button class="btn-icon" @click="editPin" title="Pin bearbeiten">
          <img src="@/assets/editIcon.svg" alt="Bleistift-Symbol">
        </button>
        <GoogleMapsButton :lat="item.lat" :lon="item.lng" class="route-button"/>
      </div>
    </div>
  </div>
</template>
<style scoped>
.card-element {
  width: 16rem;
}

.card-body {
  display: flex;
  flex-direction: column;
  padding: 1rem;
  gap: 0.75rem;
}

h5 {
  font-size: 1rem;
  font-weight: bold;
  margin: 0;
}

p {
  font-size: 0.7rem;
  margin: 0;
  color: gray;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border: 1px solid #ccc;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  flex-shrink: 0;
}

.route-button {
  flex: 1;
}
</style>