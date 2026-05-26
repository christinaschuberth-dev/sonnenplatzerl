<script setup>
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import FavoriteStatusIcon from "@/components/FavoriteStatusIcon.vue";
  import {useWeatherStore} from "@/stores/weatherStore.js";
  import GoogleMapsButton from "@/components/GoogleMapsButton.vue";

  const props = defineProps(['item']);
  const weatherStore = useWeatherStore();
</script>

<template>
  <div class="card-element" style="width: 16rem;">
    <div class="card-body">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <h5 class="card-title">{{ item.name }}</h5>
        <FavoriteStatusIcon :localeId="item.localeId"></FavoriteStatusIcon>
      </div>

      <p class="card-text">
        <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
        {{item.category.name}}
      </p>
      <p>
        {{ item.streetname !== 'null' ? item.streetname + ', ' : '' }}{{ item.postcode !== 'null' ? item.postcode + ' ' : '' }}{{ 'Wien' }}

      </p>

      <GoogleMapsButton :lat="item.location.lat" :lon="item.location.lng" class="route-button"/>
    </div>
  </div>
</template>

<style scoped>

  h5 {
    font-size: 1rem;
    font-weight: bold;
  }

  p {
    font-size: 0.7rem;
    margin-bottom: 0.7rem;
  }

  .card-element {
    width: 100%;
  }


  .card-body {
    display: flex;
    flex-direction: column;
    padding: 1rem;
    gap: 0.2rem;
  }


</style>