<script setup>
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import FavoriteStatusIcon from "@/components/FavoriteStatusIcon.vue";
  import {useWeatherStore} from "@/stores/weatherStore.js";
  import GoogleMapsButton from "@/components/GoogleMapsButton.vue";

  const props = defineProps(['item']);
  const weatherStore = useWeatherStore();

  //ab hier: TODO: for testing-> Funktionalität bauen, dann löschen
  const locale = {
    name: 'Café Hawelka',
    streetname: 'Dorotheergasse 6',
    postcode: '1010',
    city: 'Wien',
    cuisine: 'Österreichisch',
    wheelchair: true,
    outdoorSeating: true,
    email: 'office@hawelka.at',
    websiteLink: 'https://hawelka.at',
    lat: '48.2087250100687',
    lon: '16.369876827647925'
  }
</script>

<template>
  <div class="card-element" style="width: 16rem;">
    <div class="card-body">
      <h5 class="card-title">{{ item.name }}</h5>
      <FavoriteStatusIcon :localeId="item.localeId"></FavoriteStatusIcon>
      <p class="card-text">
        <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
        {{ item.streetname !== 'null' ? item.streetname + ', ' : '' }}{{ item.postcode !== 'null' ? item.postcode + ' ' : '' }}{{ 'Wien' }} </p>
      <GoogleMapsButton :lat="item.location.lat" :lon="item.location.lng" class="route-button"/>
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