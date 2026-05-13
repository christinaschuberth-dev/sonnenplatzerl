<script setup>
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import {useWeatherStore} from "@/stores/weatherStore.js";

  const props = defineProps(['item']);
  const weatherStore = useWeatherStore();

  //ab hier: TODO: for testing-> Funktionalität bauen, dann löschen
  const lat = '48.2087250100687';
  const lon = '16.369876827647925';
  const mapsURL = 'https://www.google.com/maps/dir/?api=1&origin=Current+Location&destination=' + lat + '%2C' + lon;
  function openMapsInNewTab() {
    window.open(mapsURL, "_blank")
  }
</script>

<template>
  <div class="card-element" style="width: 16rem;">
    <div class="card-body">
      <h5 class="card-title">Restaurantname</h5>
      <p class="card-text">
        <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
        Restaurantaddresse</p>
      <button @click="openMapsInNewTab" type="button" class="btn btn-primary mb-3 route-button">
        Route planen
      </button>

    </div>
  </div>
</template>

<style scoped>
  .sun-status-icon {

  }

</style>