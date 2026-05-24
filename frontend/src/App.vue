<script setup>
  import NotificationBanner from "@/components/NotificationBanner.vue";
  import {useWeatherStore} from "@/stores/weatherStore.js";
  import {onMounted} from "vue";

  const weatherStore = useWeatherStore();

  onMounted(() => {
    weatherStore.getWeather();
  })

</script>

<template>
  <RouterView />
  <NotificationBanner />
</template>

<style scoped></style>
