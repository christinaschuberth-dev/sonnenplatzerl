<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import mapboxgl from 'mapbox-gl/dist/mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import LocaleDetails from "@/components/LocaleDetails.vue";

const mapContainer = ref(null)
let map = null

onMounted(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

  map = new mapboxgl.Map({
    container: mapContainer.value,
    style: 'mapbox://styles/mapbox/standard',
    center: [16.38, 48.22],
    zoom: 15
  })

  map.on('load', () => {
    new ShadeMap({
      apiKey: import.meta.env.VITE_SHADEMAP_TOKEN,
      date: new Date(),
      color: '#01112f',
      opacity: 0.7,
      terrainSource: {
        tileSize: 256,
        maxZoom: 15,
        getSourceUrl: ({ x, y, z }) =>
            `https://s3.amazonaws.com/elevation-tiles-prod/terrarium/${z}/${x}/${y}.png`,
        getElevation: ({ r, g, b }) => (r * 256 + g + b / 256) - 32768
      },
      getFeatures: () =>
          map.querySourceFeatures('composite', { sourceLayer: 'building' })
              .filter(f => f.properties?.height)
    }).addTo(map)
  })
})

onUnmounted(() => {
  map?.remove()
  map = null
})
</script>

<template>
  <div class="wrapper">
    <div ref="mapContainer" class="map-container" />
    <LocaleDetails class="localeCard"/>
  </div>
</template>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
}

.wrapper {
  display: flex;
  justify-content: center;
  position: relative;
  width: 100%;
  height: 100vh;
}

.localeCard {
  position: absolute;
  bottom: 0;
  margin-bottom: 3vh;
  z-index: 1;
}
</style>