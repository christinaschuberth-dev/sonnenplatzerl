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
  <button @click="openMapsInNewTab" type="button" class="btn btn-primary mb-3 w-100, directions-button">
    <svg xmlns="http://www.w3.org/2000/svg" height="80px" viewBox="0 -960 960 960" width="80px" fill="#FF6D00">
      <path d="M320-360h60v-130h184v85l116-115-116-116v86H350q-12.75 0-21.37 8.62Q320-532.75 320-520v160ZM479.95-77Q468-77 456.5-81T437-93L93-437q-8-8-12-19.55t-4-23.5q0-11.95 4-23.45T93-523l344-344q8-8 19.55-12t23.5-4q11.95 0 23.45 4t19.5 12l344 344q8 8 12 19.55t4 23.5q0 11.95-4 23.45T867-437L523-93q-8 8-19.55 12t-23.5 4ZM308-308l172 172 344-344-344-344-344 344 172 172Zm172-172Z"/>
    </svg>
  </button>
</template>

<style scoped>
  .directions-button {
    width: 30px;
    height: 30px;
    background: #FF6D00;
    transform: rotate(45deg); /* macht ein Quadrat zur Raute */
    padding: 0;
    display: flex;
    align-self: flex-end;
    align-items: center;
    justify-content: center;
  }

  .directions-button svg {
    transform: rotate(-45deg); /* dreht das Icon wieder gerade */
    fill: #292929;
  }
</style>