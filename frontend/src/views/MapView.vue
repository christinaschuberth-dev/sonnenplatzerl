<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import mapboxgl from 'mapbox-gl/dist/mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import {useLocaleStore} from "@/stores/locale.js";

const localeStore = useLocaleStore();
const mapContainer = ref(null)
let map = null

onMounted(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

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
  })

  //One time when the map loads
  map.on('load', async () => {

    const bounds = map.getBounds();

    const boundingBoxCoor = {
      sw: bounds.getSouthWest(),
      ne: bounds.getNorthEast()
    }
    await localeStore.getLocaleList(boundingBoxCoor);

    const featureCollection = {
      type: "FeatureCollection",
      features: localeStore.locales.map(locale => ({
        type: "Feature",
        geometry: locale.location,
        properties: {
          name: locale.name,
          city: locale.city
        }
      }))
    };

      map.addSource('locale-data', {
        "type": "geojson",
        "data": featureCollection
      });


    map.addLayer({
      id: 'locales',
      // References the GeoJSON source defined above
      // and does not require a `source-layer`
      source: 'locale-data',
      type: 'symbol',
      layout: {
        // Set the label content to the
        // feature's `name` property
        'text-field': ['get', 'name']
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



//By every movement of the map do this
  map.on('moveend', async () =>{
    const bounds = map.getBounds();

    const boundingBoxCoor = {
      sw: bounds.getSouthWest(),
      ne: bounds.getNorthEast()
    }
    map.getSource('locale-data').setData(await localeStore.getLocaleList(boundingBoxCoor)) ;

  });
});



onUnmounted(() => {
  map?.remove()
  map = null
})

</script>

<template>
  <div ref="mapContainer" class="map-container" />
</template>

<style scoped>
.map-container {
  width: 100%;
  height: 100vh;
}
</style>