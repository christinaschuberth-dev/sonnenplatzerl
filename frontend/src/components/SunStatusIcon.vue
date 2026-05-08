<script setup>
  defineProps(['sunStatus']) //TODO: muss übergeben werden!
</script>

<template>
  <img class="sun-status-icon" v-if = "sunStatus === 'cloudy'" src = "@/assets/sunStatusIconCloudy.svg" alt = "Wolkensymbol">
  <img class="sun-status-icon" v-else-if = "sunStatus === 'sunny'" src = "@/assets/sunStatusIconSunny.svg" alt = "Sonnensymbol">
  <img class="sun-status-icon" v-else-if = "sunStatus === 'shade'" src = "@/assets/sunStatusIconShade.svg" alt = "Schattensymbol">
</template>

<style scoped>

.sun-status-icon {
  width: 50px;
  height: auto;
  align-self: flex-start;
}

</style>