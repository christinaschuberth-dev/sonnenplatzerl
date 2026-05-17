<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import mapboxgl from 'mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import LocaleDetails from "@/components/LocaleDetails.vue";
import {useNotificationStore} from "@/stores/notificationStore.js";
import {useNewPinStore} from "@/stores/newPinStore.js";
import { useRoute } from 'vue-router'
import router from "@/router/index.js";


const notificationStore = useNotificationStore();
const newPinStore = useNewPinStore();
const route = useRoute()
const mapContainer = ref(null);
let map = null;
const mapFailed = ref(false);

//Choose Location
const isPicker = route.query.picker === 'true'

function confirmLocation(){
  const center = map.getCenter();
  newPinStore.coordinates = `${center.lat.toFixed(5)}, ${center.lng.toFixed(5)}`;
  router.push('/updateFavorites');
}

//Load maps
onMounted(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

  if (!mapboxgl.supported()) {  //
    mapFailed.value = true;
    notificationStore.showMessage("WebGL wird vom Browser nicht unterstützt.");
  }

  try {
    map = new mapboxgl.Map({
      container: mapContainer.value,
      style: 'mapbox://styles/mapbox/standard',
      center: [16.38, 48.22],
      zoom: 15
    });
  } catch (err) {
      console.error(err);
      mapFailed.value = true;
      notificationStore.showMessage('Karte konnte nicht initialisiert werden. ' +
          'Versuchen Sie, die App in einem anderen Browser zu verwenden.');
  }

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

  // Add geolocate control to the map.
  const geolocate = new mapboxgl.GeolocateControl({
    positionOptions: {
      enableHighAccuracy: true
    },
    // When active, map will receive updates to the device's location as it changes.
    trackUserLocation: true,
    // Arrow next to the location dot to indicate which direction the device is heading.
    showUserHeading: true
  })
  map.addControl(geolocate);

});

onUnmounted(() => {
  map?.remove()
  map = null
});


</script>

<template>
  <div class="wrapper">
    <div ref="mapContainer" class="map-container" />
    <LocaleDetails class="localeCard"/>
  </div>

  <!--Choose Location-->
  <div v-if="isPicker" class="pin">📍</div>
  <div v-if="isPicker" class="confirm-btn">
    <button class="btn btn-primary w-100" @click="confirmLocation">
      Standort bestätigen
    </button>
  </div>
  <div v-if="isPicker" class="confirm-btn">
    <button class="btn btn-primary w-100" @click="confirmLocation">
      Standort bestätigen
    </button>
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

.pin {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -100%);
  z-index: 1;
}

.confirm-btn {
  position: absolute;
  bottom: 20px;
  left: 10px;
  right: 10px;
  z-index: 1;
}
</style>