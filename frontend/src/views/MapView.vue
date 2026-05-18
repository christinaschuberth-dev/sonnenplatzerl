<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import mapboxgl from 'mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import {useLocaleStore} from "@/stores/locale.js";
import LocaleDetails from "@/components/LocaleDetails.vue";
import {useNotificationStore} from "@/stores/notificationStore.js";


import basicPin from "@/assets/icons/basicPin.png";
import pubPin from "@/assets/icons/pubPinSun.png";
import barPin from "@/assets/icons/barPinSun.png";
import cafePin from "@/assets/icons/cafePinSun.png";
import publicBuildingPin from "@/assets/icons/publicBuildingPinSun.png";
import restaurantPin from "@/assets/icons/restaurantPinSun.png";
import starPin from "@/assets/icons/starPinSun.png";
import pubPinDark from "@/assets/icons/pubPinDark.png";
import restaurantPinDark from "@/assets/icons/restaurantPinDark.png";
import barPinDark from "@/assets/icons/barPinDark.png";
import cafePinDark from "@/assets/icons/cafePinDark.png";
import starPinDark from "@/assets/icons/starPinDark.png";
import LocaleDetails from "@/components/LocaleDetails.vue";
import * as shadeMap from "vue-router/dist/index-BzEKChPW.d.ts";
import { useRoute, useRouter } from 'vue-router'
import { useOutdoorAreaStore } from '@/stores/outdoorAreaStore'

const outdoorAreaStore = useOutdoorAreaStore()
const notificationStore = useNotificationStore();
const mapContainer = ref(null);
let map = null;
const featureCollection = ref();
const outlineCollection = ref();
const mapFailed = ref(false);
const localeStore = useLocaleStore();

const route = useRoute();
const router = useRouter();

const isPicker = computed(() => route.query.picker === 'true');
const isOutdoorPicker = computed(() => route.query.mode === 'outdoor');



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
        inSun: true,
        name: locale.name,
        city: locale.city,
        localeId: locale.localeId
      }
    }))
  };

  return featureCollection;
}

const getOutlines = async () => {
  console.log(localeStore.locales)
  const ids = localeStore.locales.map(locale => locale.localeId);

  //check if store is working properly
  await localeStore.getLocaleOutlineList(ids);

  outlineCollection.value = {
    type: "FeatureCollection",
    features: localeStore.outlines
        .filter(locale => locale.outline !== null)
        .map(locale => ({
          type: "Feature",
          geometry: JSON.parse(locale.outline), //the typ will be sent in DTO
          properties: {
            id: locale.id
          }
        }))
  };
}


onMounted(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

  if (!mapboxgl.supported()) {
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
        //as soon as image is loaded, add to Mapbox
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
      loadIcon(barPinDark, 'barPinDark'),
      loadIcon(pubPin, 'pubPin'),
      loadIcon(pubPinDark, 'pubPinDark'),
      loadIcon(cafePin, 'cafePin'),
      loadIcon(cafePinDark,  'cafePinDark'),
      loadIcon(starPin, 'starPin'),
      loadIcon(starPinDark, 'starPinDark'),
      loadIcon(publicBuildingPin, 'publicBuildingPin'),
      loadIcon(restaurantPin, 'restaurantPin'),
      loadIcon(restaurantPinDark, 'restaurantPinDark')
    ]);


    map.addLayer({
      id: 'locales',
      source: 'locale-data',
      type: 'symbol',
      layout: {
        'icon-image': [
          'case',
          ['==', ['get', 'label'], 'pub'],
          ['case', ['==', ['get', 'inSun'], true],
            'pubPin', //if inSun true than use light Ping
            'pubPinDark' //if false dark Pin
          ],
          ['==', ['get', 'label'], 'bar'],
          ['case', ['==', ['get', 'inSun'], true],
            'barPin',
            'barPinDark'
          ],
          ['==', ['get', 'label'], 'restaurant'],
          ['case', ['==', ['get', 'inSun'], true],
            'restaurantPin',
            'restaurantPinDark'
          ],
          ['==', ['get', 'label'], 'cafe'],
          ['case', ['==', ['get', 'inSun'], true],
            'cafePin',
            'cafePinDark'
          ],
          ['==', ['get', 'label'], 'star'],
          ['case', ['==', ['get', 'inSun'], true],
            'starPin',
            'starPinDark'
          ],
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

    //make another get request for all polygone -> store polygone in seperate array
    await getOutlines();

    map.addSource('outlines', {
      type: 'geojson',
      data: outlineCollection.value
    });

    map.addLayer({
      id: 'outlines-layer',
      type: 'fill',
      source: 'outlines',
      paint: {
        'fill-color': 'rgba(255,0,54,0.5)',
        'fill-opacity': 1
      }
    })

    //addLayer for polygone

    const shadeMap = new ShadeMap({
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

    //check if the location is in the sun or not
    shadeMap.on('idle', async () => {
      for (const locale of featureCollection.value.features) {
        const [lng, lat] = locale.geometry.coordinates;
        const point = map.project([lng, lat]);
        const x = Math.round(point.x);
        const y = Math.round(point.y);
        const inTheSun = await shadeMap.isPositionInSun(x, y) ;
        console.log(inTheSun);
        //console.log(`Position ${lat},${lng} is in ${inTheSun ? 'sun' : 'shade'}`);

        locale.properties.inSun = inTheSun;
      }



      map.getSource('locale-data').setData(featureCollection.value);
    });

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

  map.on('click', 'locales', (e) => {
    const feature = e.features[0]
    console.log('HIER SIND DIE PROPERTIES:', feature.properties) // schauen was drin ist
  })

  //By every movement of the map do this
  map.on('moveend', async () =>{

    await updateLocales();

    map.getSource('locale-data').setData(featureCollection.value) ;

    await getOutlines();

    map.getSource('outlines').setData(outlineCollection.value);


  });

});

//Add Layer to draw outdoor Area to the map.
function confirmCoordinate() {  //for user draws OutDoorArea
  const center = map.getCenter();
  outdoorAreaStore.addCoordinate(center.lat, center.lng);
  updatePickerLine();
}

function removeCoordinate() {   //for user draws OutDoorArea
  outdoorAreaStore.removeLastCoordinate();
  updatePickerLine();
}

function finish() {   //for user draws OutDoorArea
  const coords = outdoorAreaStore.coordinates;
  if (coords[0].lat !== coords[coords.length - 1].lat) {
    outdoorAreaStore.addCoordinate(coords[0].lat, coords[0].lng)
  }
  // TODO: ans Backend schicken
  router.push('/');
}
function updatePickerLine() {
  // Mapbox expects [lng, lat] -> change data format from Store
  const coords = outdoorAreaStore.coordinates.map(c => [c.lng, c.lat]);

  //build GeoJSON Object from coordinates
  const geojson = {
    type: 'Feature',
    geometry: {
      type: 'LineString',  // line between several dots
      coordinates: coords
    }
  }

  if (map.getSource('picker-line')) {
    //if source exists -> update data
    map.getSource('picker-line').setData(geojson);
  } else {
    //if source doesn't exist -> new data
    map.addSource('picker-line', {
      type: 'geojson',
      data: geojson
    })
    // add layer to source for drawing
    map.addLayer({
      id: 'picker-line-layer',
      type: 'line',
      source: 'picker-line',
      paint: {
        'line-color': '#FF6D00',
        'line-width': 2
      }
    });
  }
}



onUnmounted(() => {
  map?.remove();
  map = null;
});


</script>

<template>
  <div class="wrapper">
    <div ref="mapContainer" class="map-container" />
    <LocaleDetails class="localeCard"/>
  </div>
  <div class="wrapper">
    <div ref="mapContainer" class="map-container" />

    <!-- Pin -->
    <div v-if="isPicker" class="pin">📍</div>

    <!-- Outdoor Picker Buttons -->
    <div v-if="isOutdoorPicker" class="picker-buttons">
      <button class="btn btn-primary w-100 mb-2" @click="confirmCoordinate">
        Koordinate bestätigen
      </button>
      <button
          class="btn btn-secondary w-100 mb-2"
          :disabled="outdoorAreaStore.coordinates.length === 0"
          @click="removeCoordinate">
        Letzte Koordinate löschen
      </button>
      <button
          class="btn btn-success w-100"
          :disabled="outdoorAreaStore.coordinates.length < 3"
          @click="finish">
          Fertig
      </button>
    </div>
  </div>
  <LocaleDetails v-if="!isPicker" class="locale-card"/>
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

.locale-card {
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
  font-size: 2rem;
  z-index: 1;
  pointer-events: none;
}

.picker-buttons {
  position: absolute;
  bottom: 20px;
  left: 10px;
  right: 10px;
  z-index: 1;
}
</style>