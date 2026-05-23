<script setup>
import GoogleMapsButton from "@/components/GoogleMapsButton.vue";
import {useWeatherStore} from "@/stores/weatherStore.js";
import SunStatusIcon from "@/components/SunStatusIcon.vue";
import {useFavoritesStore} from "@/stores/favoritesStore.js";
import { useNewPinStore } from '@/stores/newPinStore.js'
import { useRouter } from 'vue-router'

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
      <button class="btn btn-danger btn-sm" @click="deletePin(item.pinId)">🗑️ Pin löschen</button>
      <button class="btn btn-secondary btn-sm" @click="editPin">✏️ Pin bearbeiten</button>
      <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
      <GoogleMapsButton :lat="item.lat" :lon="item.lng" class="route-button"/>
    </div>
  </div>
</template>
<style scoped>
h5 {
  font-size: 1rem;
  font-weight: bold;
  margin-bottom: 1rem;
}

p {
  font-size: 0.7rem;
  margin-bottom: 0.7rem;
}
</style>