<script setup>
import { ref, onMounted, onUnmounted, onBeforeMount, computed, watch } from 'vue'
import mapboxgl from 'mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import {useLocaleStore} from "@/stores/locale.js";
import {useNotificationStore} from "@/stores/notificationStore.js";
import {useNewPinStore} from "@/stores/newPinStore.js";
import { usePendingOutlineStore } from '@/stores/pendingOutlineStore.js'
import { useShadeMapStore } from '@/stores/shadeMapStore.js'

import SearchBar from "@/components/SearchBar.vue";
import basicPin from "@/assets/icons/basicPin.png";
import basicPinDark from "@/assets/icons/basicPinDark.png";
import pubPin from "@/assets/icons/pubPinSun.png";
import pubPinDark from "@/assets/icons/pubPinDark.png";
import pubPinDisabled from "@/assets/icons/pubPinDisabled.png";
import barPin from "@/assets/icons/barPinSun.png";
import barPinDark from "@/assets/icons/barPinDark.png";
import barPinDisabled from "@/assets/icons/barPinDisabled.png";
import cafePin from "@/assets/icons/cafePinSun.png";
import cafePinDark from "@/assets/icons/cafePinDark.png";
import cafePinDisabled from "@/assets/icons/cafePinDisabled.png";
import publicBuildingPin from "@/assets/icons/publicBuildingPinSun.png";
import restaurantPin from "@/assets/icons/restaurantPinSun.png";
import restaurantPinDark from "@/assets/icons/restaurantPinDark.png";
import restaurantPinDisabled from "@/assets/icons/restaurantPinDisabled.png";
import starPin from "@/assets/icons/starPinSun.png";
import starPinDark from "@/assets/icons/starPinDark.png";
import LocaleDetails from "@/components/LocaleDetails.vue";
import { useRoute, useRouter } from 'vue-router'
import { useOutdoorAreaStore } from '@/stores/outdoorAreaStore'
import starPinDisabled from "@/assets/icons/starPinDisabled.png";

const outdoorAreaStore = useOutdoorAreaStore()
const notificationStore = useNotificationStore();
const newPinStore = useNewPinStore();
const mapContainer = ref(null);
let map = null;

const route = useRoute();
const router = useRouter();
const outlineCollection = ref();
const mapFailed = ref(false);
const localeStore = useLocaleStore();
let shadeMap = null;
const currentBounds = ref(null);
const currentCategory = ref('');
const inSunMap = ref({});
const featureCollection = ref({});
const moveMap = ref(false);
const isPicker = computed(() => route.query.picker === 'true');
const isOutdoorPicker = computed(() => route.query.mode === 'outdoor');
const showLocaleDetails = ref(false);

//Admin Review----------------------------------------------------
const pendingOutlineStore = usePendingOutlineStore();
const isAdminReview = computed(() => route.query.mode === 'adminReview');
//----------------------------------------------------------------

//Sun Slider------------------------------------------------------
const shadeMapStore = useShadeMapStore();

watch(() => shadeMapStore.currentDate, (newDate) => {
  if (shadeMap) {
    shadeMap.setDate(newDate);
  }
})
//----------------------------------------------------------------


const handleInputValue = (newValue) => {
  currentCategory.value = newValue;
}


const buildFeatureCollection = () => {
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
        inSun: null,
        hasOutdoor: locale.outdoorSeating,
        name: locale.name,
        city: locale.city,
        localeId: locale.localeId
      }
    }))
  };

  console.log(featureCollection.value);
}



const updateLocales = async () => {
  if(!map){ //in case user leaves page before map is fully loaded, this prevents error in console
    return;
  }
  const bounds = map.getBounds();

  const boundingBoxCoor = {
    sw: bounds.getSouthWest(),
    ne: bounds.getNorthEast()
  }
  await localeStore.getLocaleList(boundingBoxCoor);
  buildFeatureCollection();
}

const refreshMap = () => {
  if (!map.getSource('locale-data')) return;
  buildFeatureCollection();
  map.getSource('locale-data').setData(featureCollection.value);

  if (shadeMap) {
    shadeMap.setDate(new Date());
  }
}

const getOutlines = async () => {
  //console.log(localeStore.locales)
  const ids = localeStore.locales.map(locale => locale.localeId);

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


//Choose Location

function confirmLocation(){
  const center = map.getCenter();
  newPinStore.coordinates = `${center.lat.toFixed(5)}, ${center.lng.toFixed(5)}`;
  router.push('/updateFavorites');
}

//Profile Icon function

function goToFavorites() {
  router.push('/favorites');
}


//Functions for adding outdoor area

function confirmCoordinate() {
  const center = map.getCenter();
  outdoorAreaStore.addCoordinate(center.lat, center.lng);
  updatePickerLine();
}

function removeCoordinate() {
  outdoorAreaStore.removeLastCoordinate();
  updatePickerLine();
}

async function finish() {
  const coords = outdoorAreaStore.coordinates;
  if (coords[0].lat !== coords[coords.length - 1].lat) {
    outdoorAreaStore.addCoordinate(coords[0].lat, coords[0].lng);
    updatePickerLine();
  }
  await outdoorAreaStore.saveOutdoorArea()
  notificationStore.showMessage('Danke! Der Außenbereichwurde eingereicht und wird in Kürze von einem Admin freigegeben.', 'success');
  router.push('/map')
}

//Admin functions----------------------------------------------------------
async function approve() {
  const outline = pendingOutlineStore.currentOutline
  await pendingOutlineStore.approveOutline(outline.id)
  if (pendingOutlineStore.hasMore) {
    // nächstes Polygon anzeigen
    showNextOutline()
  } else {
    router.push('/admin')
  }
}

async function reject() {
  const outline = pendingOutlineStore.currentOutline
  await pendingOutlineStore.rejectOutline(outline.id)
  if (pendingOutlineStore.hasMore) {
    showNextOutline()
  } else {
    router.push('/admin')
  }
}

function showNextOutline() {
  const outline = pendingOutlineStore.currentOutline
  if (outline) {
    const geojson = JSON.parse(outline.outline)
    map.getSource('admin-review-outline').setData({
      type: 'Feature',
      geometry: geojson
    })
    const coords = geojson.coordinates[0]
    const bounds = coords.reduce((b, c) => b.extend(c), new mapboxgl.LngLatBounds(coords[0], coords[0]))
    map.fitBounds(bounds, { padding: 50 })
  }
}
//------------------------------------------------------------------------

function updatePickerLine() {
  const coords = outdoorAreaStore.coordinates.map(c => [c.lng, c.lat])
  const geojson = {
    type: 'Feature',
    geometry: { type: 'LineString', coordinates: coords }
  }
  if (map.getSource('picker-line')) {
    map.getSource('picker-line').setData(geojson)
  } else {
    map.addSource('picker-line', { type: 'geojson', data: geojson })
    map.addLayer({
      id: 'picker-line-layer',
      type: 'line',
      source: 'picker-line',
      paint: { 'line-color': '#FF6D00', 'line-width': 2 }
    })
  }
}

//Load maps
onMounted(() => {
  mapboxgl.accessToken = import.meta.env.VITE_MAPBOX_TOKEN

  if (!mapboxgl.supported()) {
    mapFailed.value = true;
    notificationStore.showMessage("WebGL wird vom Browser nicht unterstützt.");
  }

  try {
    console.log(mapContainer.value);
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
  // ON LOAD --------------------------------------------------------------------------------------------
  map.on('load', async () => {

    await updateLocales();

    const bounds = map.getBounds();
    currentBounds.value = {
      sw: bounds.getSouthWest(),
      ne: bounds.getNorthEast()
    };

    console.log(currentBounds.value);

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

    // LOAD ICONS --------------------------------------------------------------------------------------------
    await Promise.all([
      loadIcon(basicPin, 'basicPin'),
      loadIcon(basicPinDark, 'basicPinDark'),
      loadIcon(barPin, 'barPin'),
      loadIcon(barPinDark, 'barPinDark'),
      loadIcon(barPinDisabled, 'barPinDisabled'),
      loadIcon(pubPin, 'pubPin'),
      loadIcon(pubPinDark, 'pubPinDark'),
      loadIcon(pubPinDisabled, 'pubPinDisabled'),
      loadIcon(cafePin, 'cafePin'),
      loadIcon(cafePinDark, 'cafePinDark'),
      loadIcon(cafePinDisabled, 'cafePinDisabled'),
      loadIcon(starPin, 'starPin'),
      loadIcon(starPinDark, 'starPinDark'),
      loadIcon(starPinDisabled, 'starPinDisabled'),
      loadIcon(publicBuildingPin, 'publicBuildingPin'),
      loadIcon(restaurantPin, 'restaurantPin'),
      loadIcon(restaurantPinDark, 'restaurantPinDark'),
      loadIcon(restaurantPinDisabled, 'restaurantPinDisabled')
    ]);

    await getOutlines();

    // OUTLINES LAYER --------------------------------------------------------------------------------------------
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
    });

    // MAPBOX LAYER --------------------------------------------------------------------------------------------
    map.addSource('mapbox-buildings', {
      type: 'vector',
      url: 'mapbox://mapbox.mapbox-streets-v8'
    });

    map.addLayer({
      id: 'buildings-hidden',
      type: 'fill',
      source: 'mapbox-buildings',
      'source-layer': 'building',
      paint: {
        'fill-opacity': 0
      }
    });

    // LOCALES LAYER --------------------------------------------------------------------------------------------
    map.addSource('locale-data', {
      "type": "geojson",
      "data": featureCollection.value
    });

    map.addLayer({
      id: 'locales',
      source: 'locale-data',
      type: 'symbol',
      slot: 'top',
      layout: {
        'icon-image': [
          'case',
          // PUB
          ['==', ['get', 'label'], 'pub'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'pubPinDisabled',
            ['==', ['get', 'inSun'], true], 'pubPin',
            'pubPinDark'
          ],
          // BAR
          ['==', ['get', 'label'], 'bar'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'barPinDisabled',
            ['==', ['get', 'inSun'], true], 'barPin',
            'barPinDark'
          ],
          // RESTAURANT
          ['==', ['get', 'label'], 'restaurant'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'restaurantPinDisabled',
            ['==', ['get', 'inSun'], true], 'restaurantPin',
            'restaurantPinDark'
          ],
          // CAFE
          ['==', ['get', 'label'], 'cafe'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'cafePinDisabled',
            ['==', ['get', 'inSun'], true], 'cafePin',
            'cafePinDark'
          ],
          // STAR
          ['==', ['get', 'label'], 'star'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'starPinDisabled',
            ['==', ['get', 'inSun'], true], 'starPin',
            'starPinDark'
          ],
          'basicPin'
        ],
        'icon-size': 0.6,
        'icon-anchor': 'bottom',
        'icon-allow-overlap': true,
        'icon-ignore-placement': true,
      },
      paint: {
        'icon-opacity': 1.0,
      }
    });

    await new Promise(resolve => map.once('idle', resolve));

    // SHADE - MAP --------------------------------------------------------------------------------------------
    shadeMap = new ShadeMap({
      apiKey: import.meta.env.VITE_SHADEMAP_TOKEN,
      date: new Date(),
      color: 'rgb(4,23,57)',
      opacity: 0.2,
      terrainSource: {
        tileSize: 256,
        maxZoom: 15,
        getSourceUrl: ({ x, y, z }) =>
            `https://s3.amazonaws.com/elevation-tiles-prod/terrarium/${z}/${x}/${y}.png`,
        getElevation: ({ r, g, b }) => (r * 256 + g + b / 256) - 32768
      },
      getFeatures: () => {
        const buildings = map.querySourceFeatures('mapbox-buildings', {sourceLayer: 'building'})
            .filter(f => f.properties?.height)

        //console.log('Gebäude für ShadeMap:', buildings.length);
        return buildings;
      }
    }).addTo(map);

    shadeMap.on('idle', async () => {
      const mapCanvas = map.getCanvas();
      const rect = mapCanvas.getBoundingClientRect();

      // Direkt über Store iterieren, nicht über featureCollection
      for (const locale of localeStore.locales) {
        const point = map.project([locale.location.lng, locale.location.lat]);

        const x = Math.round(point.x + rect.left);
        const y = Math.round(point.y + rect.top);

        const inTheSun = await shadeMap.isPositionInSun(x, y);

        // localeId ist hier verfügbar weil wir direkt aus dem Store lesen
        inSunMap.value[locale.localeId] = inTheSun;
      }

      map.getSource('locale-data').setData(featureCollection.value);
    });

    //ADMIN REVIEW------------------------------------------------------------------------------------------
    if (isAdminReview.value) {
      const outline = pendingOutlineStore.currentOutline
      if (outline) {
        const geojson = JSON.parse(outline.outline)
        map.addSource('admin-review-outline', {
          type: 'geojson',
          data: { type: 'Feature', geometry: geojson }
        })
        map.addLayer({
          id: 'admin-review-layer',
          type: 'fill',
          source: 'admin-review-outline',
          paint: {
            'fill-color': 'rgba(0, 128, 255, 0.5)',
            'fill-opacity': 1
          }
        })
        // zur Outline zoomen
        const coords = geojson.coordinates[0]
        const bounds = coords.reduce((b, c) => b.extend(c), new mapboxgl.LngLatBounds(coords[0], coords[0]))
        map.fitBounds(bounds, { padding: 50 })
      }
    }


  });

    // LOCATION --------------------------------------------------------------------------------------------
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

  //show LocaleDetails when clicking on locale symbol on map
  let clickedOnLocale = false;

  map.on('click', 'locales', (e) => {
    clickedOnLocale = true;
    const localeId = e.features[0].properties.localeId;
    const locale = localeStore.locales.find(l => l.localeId === localeId);
    localeStore.setSelectedLocale(locale);
    showLocaleDetails.value = true;
    console.log(locale)
    console.log('Lokal Kategorie:' + locale.category.name)
    console.log('streetname:', locale.streetname, typeof locale.streetname)
    console.log('streetname:', JSON.stringify(locale.streetname))
  });

  //hide localeDetails when clicking on any other part of the map
  map.on('click', (e) => {
  if (clickedOnLocale) {
    clickedOnLocale = false;
    return;
  }
  showLocaleDetails.value = false
});


  // MOVE - MAP ------------------------------------------------------------------------------------------
  map.on('moveend', async () => {
    const bounds = map.getBounds();
    currentBounds.value = {
      sw: bounds.getSouthWest(),
      ne: bounds.getNorthEast()
    };

    console.log(currentBounds.value);

    const categories = ['restaurant', 'cafe', 'bar', 'pub'];

    if (categories.includes(currentCategory.value)) { //currentCategory is emitted from searchbar
      await localeStore.getLocaleListFromCategory(currentBounds.value, currentCategory.value);
      buildFeatureCollection();

    } else if (currentCategory.value) {
      await localeStore.searchByName(currentCategory.value);
      buildFeatureCollection();

    } else {
      await updateLocales();
    }

    if (currentCategory.value){
      moveMap.value = true;
    } else {
      moveMap.value = false;
    }

    map.getSource('locale-data').setData(featureCollection.value);
    await getOutlines();
    map.getSource('outlines').setData(outlineCollection.value);
  });


});



onUnmounted(() => {
  map?.remove();
  map = null;
});


</script>

<template>
  <div class="wrapper">
    <div ref="mapContainer" class="map-container" />
    <div class="d-flex">
      <div class="searchOverlay d-flex flex-column justify-content-start">
        <SearchBar
            :boundingBox="currentBounds"
            @localesUpdated="refreshMap"
            @inputValue="handleInputValue"
            :inSunMap="inSunMap"/>
      </div>
      <div class="searchOverlayUser">
        <button  class="btn btn-transparent" @click="goToFavorites"><img class="userProfil" src="@/assets/downloadIcons/person-circle-outline.png" alt="Profil-Icon"></button>
      </div>
    </div>

    <!-- Pin for both Picker Modi -->
    <div v-if="isPicker" class="pin">📍</div>

    <!-- Normal Picker Button (for user Pins) -->
    <div v-if="isPicker && !isOutdoorPicker" class="confirm-btn">
      <button class="btn btn-primary w-100" @click="confirmLocation">
        Standort bestätigen
      </button>
    </div>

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

    <!-- Admin Buttons -->
    <div v-if="isAdminReview" class="admin-buttons">
      <button class="btn btn-success w-100 mb-2" @click="approve">
        ✅ Bestätigen
      </button>
      <button class="btn btn-danger w-100 mb-2" @click="reject">
        ❌ Verwerfen
      </button>
      <button class="btn btn-secondary w-100" @click="router.push('/admin')">
        📋 Zurück zur Liste
      </button>
    </div>
  <LocaleDetails v-if="showLocaleDetails && !isPicker" class="locale-card"/>
  </div>
</template>

<style scoped>
.searchOverlay {
  position: absolute;
  top: 15px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 10;
  width: 90%;
  max-width: 100vw;

}

.btn-search{
  width: 16rem;
}

.searchOverlayUser {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(48%);
  z-index: 10;
  width: 90%;
  max-width: 100vw;

}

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
    left: 0;
    right: 0;
    z-index: 1;
  }

  .locale-card.visible {
    transform: translateY(0);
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

  .confirm-btn {
    position: absolute;
    bottom: 20px;
    left: 10px;
    right: 10px;
    z-index: 1;
  }

</style>