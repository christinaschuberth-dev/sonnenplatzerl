<script setup>
  const props = defineProps(['lat', 'lon'])
  const lat = props.lat;
  const lon = props.lon;
  const mapsURL = 'https://www.google.com/maps/dir/?api=1&origin=Current+Location&destination=' + lat + '%2C' + lon;

  function openMapsInNewTab() {
    window.open(mapsURL, "_blank")
  }
</script>

<template>
  <button @click="openMapsInNewTab" type="button" class="btn btn-primary  w-100, route-button">
    Route planen
  </button>
</template>

<style scoped>

</style>