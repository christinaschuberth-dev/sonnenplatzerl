<script setup>
import { ref, onMounted, onUnmounted, onBeforeMount } from 'vue'
import mapboxgl from 'mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import {useLocaleStore} from "@/stores/locale.js";


import basicPin from "@/assets/icons/basicPin.png";
import pubPin from "@/assets/icons/pubPinSun.png";
import barPin from "@/assets/icons/barPinSun.png";
import cafePin from "@/assets/icons/cafePinSun.png";
import publicBuildingPin from "@/assets/icons/publicBuildingPinSun.png";
import restaurantPin from "@/assets/icons/restaurantPinSun.png";
import favPin from "@/assets/icons/starPinSun.png";
import LocaleDetails from "@/components/LocaleDetails.vue";
import {useNotificationStore} from "@/stores/notificationStore.js";

const notificationStore = useNotificationStore();
const mapContainer = ref(null);
let map = null;
const featureCollection = ref();
const mapFailed = ref(false);
const localeStore = useLocaleStore();


const updateLocales = async () =>{
  const bounds = map.getBounds();

  const boundingBoxCoor = {
    sw: bounds.getSouthWest(),
    ne: bounds.getNorthEast()
  }
  await localeStore.getLocaleList(boundingBoxCoor);

  featureCollection.value = {
    type: "FeatureCollection",
    features: localeStore.locales.map(locale => ({
      type: "Feature",
      geometry: {
        type: "Point",
        coordinates: [locale.location.lng, locale.location.lat]
      },
      properties: {
        label: locale.category.name,
        name: locale.name,
        city: locale.city
      }
    }))
  };

  return featureCollection;
}

onBeforeMount(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

  if (!mapboxgl.supported()) {  //
    mapFailed.value = true;
    notificationStore.showMessage("WebGL wird vom Browser nicht unterstützt.");
  }

  try {
    map = new mapboxgl.Map({
      container: mapContainer.value,
      style: 'mapbox://styles/mapbox/standard',
      config: {
        basemap: {
          //lightPreset: 'dusk',
          showPointOfInterestLabels: false
        }
      },
      center: [16.38, 48.22],
      zoom: 15
    });
  } catch (err) {
      console.error(err);
      mapFailed.value = true;
      notificationStore.showMessage('Karte konnte nicht initialisiert werden. ' +
          'Versuchen Sie, die App in einem anderen Browser zu verwenden.');
  }

  //One time when the map loads
  map.on('load', async () => {

    await updateLocales();

    map.addSource('locale-data', {
      "type": "geojson",
      "data": featureCollection.value
    });


    const loadIcon = (url, name) => new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => {
        // Sobald das Bild geladen ist, wird es Mapbox übergeben
        if (!map.hasImage(name)) {
          map.addImage(name, img);
        }
        resolve();
      };
      img.onerror = (e) => {
        console.error("Fehler beim Rendern des SVG-Objekts:", e);
        reject(e);
      };
      img.src = url; // Hier wird die Import-URL zugewiesen
    });

    await Promise.all([
      loadIcon(basicPin, 'basicPin'),
      loadIcon(barPin, 'barPin'),
      loadIcon(pubPin, 'pubPin'),
      loadIcon(cafePin, 'cafePin'),
      loadIcon(favPin, 'favPin'),
      loadIcon(publicBuildingPin, 'publicBuildingPin'),
      loadIcon(restaurantPin, 'restaurantPin')
    ]);


    map.addLayer({
      id: 'locales',
      source: 'locale-data',
      type: 'symbol',
      layout: {
        'icon-image': [
            'match',
            ['get', 'label'],
            'pub', 'pubPin',
            'restaurant', 'restaurantPin',
            'cafe', 'cafePin',
            'bar', 'barPin',
            'food_court', 'restaurantPin',
            'fast_food', 'restaurantPin',
            'publicBuilding', 'publicBuildingPin',
            'basicPin'
        ],
        'icon-size': 0.6,
        'icon-anchor': 'bottom',
        //'text-field': ['get', 'name']
      },
      paint: {
        'icon-opacity': 1.0,
      }
    });

    new ShadeMap({
      apiKey: import.meta.env.VITE_SHADEMAP_TOKEN,
      date: new Date(),
      color: '#01112f',
      opacity: 0.7,
      terrainSource: {
        tileSize: 256,
        maxZoom: 15,
        getSourceUrl: ({x, y, z}) =>
            `https://s3.amazonaws.com/elevation-tiles-prod/terrarium/${z}/${x}/${y}.png`,
        getElevation: ({r, g, b}) => (r * 256 + g + b / 256) - 32768
      },
      getFeatures: () =>
          map.querySourceFeatures('composite', {sourceLayer: 'building'})
              .filter(f => f.properties?.height)
    }).addTo(map)
  });

  // Add geolocate control to the map.
  const geolocate = new mapboxgl.GeolocateControl({
      positionOptions: {
        enableHighAccuracy: true
      },
      // When active, map will receive updates to the device's location as it changes.
      trackUserLocation: true,
      // Arrow next to the location dot to indicate which direction the device is heading.
      showUserHeading: true
  });

  map.addControl(geolocate);

  //By every movement of the map do this
  map.on('moveend', async () =>{

    await updateLocales();

    map.getSource('locale-data').setData(featureCollection.value) ;


  });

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