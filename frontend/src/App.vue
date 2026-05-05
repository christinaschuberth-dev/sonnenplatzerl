<script setup>

  import {useWeatherStore} from "@/stores/weatherStore.js";
  import {onMounted} from "vue";

  const weatherStore = useWeatherStore();

  onMounted(() => {
    weatherStore.getWeather();
  })

</script>

<template>
  <RouterView />
</template>

<style scoped></style>
