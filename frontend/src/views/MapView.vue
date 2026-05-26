<script setup>
import {ref, onMounted, onUnmounted, onBeforeMount, computed, watch, nextTick} from 'vue'
import mapboxgl from 'mapbox-gl'
import ShadeMap from 'mapbox-gl-shadow-simulator'
import 'mapbox-gl/dist/mapbox-gl.css'
import {useLocaleStore} from "@/stores/locale.js";
import {useNotificationStore} from "@/stores/notificationStore.js";
import {useNewPinStore} from "@/stores/newPinStore.js";
import {useUserStore} from "@/stores/user.js";
import {useFavoritesStore} from "@/stores/favoritesStore.js";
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
import barPinSelected from "@/assets/icons/barPinSelected.png";
import pubPinSelected from "@/assets/icons/pubPinSelected.png";
import restaurantPinSelected from "@/assets/icons/restaurantPinSelected.png";
import starPinSelected from "@/assets/icons/starPinSelected.png";
import cafePinSelected from "@/assets/icons/cafePinSelected.png";
import starPinDisabled from "@/assets/icons/starPinDisabled.png";
import SidePanel from "@/components/SidePanel.vue";
import infoIcon from "@/assets/icons/info.png";
import checkIcon from "@/assets/icons/check.png";
import deleteIcon from "@/assets/icons/delete.png";
import finishFlagIcon from "@/assets/icons/finish.png";
import {useOutdoorAreaStore} from "@/stores/outdoorAreaStore.js";
import {useRoute, useRouter} from "vue-router";
import SunSlider from "@/components/SunSlider.vue";

const showSlider = ref(false);
let geolocate = null;

const outdoorAreaStore = useOutdoorAreaStore()
const notificationStore = useNotificationStore();
const newPinStore = useNewPinStore();
const userStore = useUserStore();
const localeStore = useLocaleStore();
const favoritesStore = useFavoritesStore();
const showUserMenu = ref(false);

const route = useRoute();
const router = useRouter();


const mapContainer = ref(null);
const selectedLocaleId = ref(null);
let map = null;

const closeUserMenu = (e) => {
  showUserMenu.value = false;
}

const outlineCollection = ref();
const mapFailed = ref(false);
let shadeMap = null;
const currentBounds = ref(null);
const currentCategory = ref('');
const inSunMap = ref({});
const featureCollection = ref({});
const moveMap = ref(false);
const isPicker = computed(() => route.query.picker === 'true');
const isOutdoorPicker = computed(() => route.query.mode === 'outdoor');
const showLocaleDetails = ref(false);
const showList = ref(false);
const searchInput = ref('');
const infoOpen = ref(false);


//teste datum
const testDate = ref(new Date());

const zoomTooLow = ref(false);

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

//for less requests at mobile size
const getLimit = () => {
  console.log('window.innerWidth:', window.innerWidth);
  console.log('limit:', window.innerWidth < 768 ? 12 : 30);
  return window.innerWidth < 768 ? 12 : 30;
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
        inSun: inSunMap.value[locale.localeId] ?? null,
        hasOutdoor: locale.outdoorSeating,
        name: locale.name,
        city: locale.city,
        localeId: locale.localeId,
        selected: locale.localeId === selectedLocaleId.value,
        isFavorite: favoritesStore.isFavorite(locale.localeId)
      }
    }))
  };

  console.log(featureCollection.value);
}



const moveMarkersToTop = () => {
  if (!map || !map.getSource('locale-data')) return;
  if (!map.getLayer('locales')) return;

    map.removeLayer('locales');
    map.addLayer({
      id: 'locales',
      source: 'locale-data',
      type: 'symbol',
      layout: {
        'icon-image': [
          'case',
          // FAVORIT
          ['==', ['get', 'isFavorite'], true],
          ['case',
            ['==', ['get', 'selected'], true], 'starPinSelected',
            ['==', ['get', 'inSun'], true], 'starPin',
            'starPinDark'
          ],
          // PUB
          ['all', ['==', ['get', 'label'], 'pub'], ['==', ['get', 'selected'], true]],
          'pubPinSelected',
          ['==', ['get', 'label'], 'pub'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'pubPinDisabled',
            ['==', ['get', 'inSun'], true], 'pubPin',
            'pubPinDark'
          ],
          // BAR
          ['all', ['==', ['get', 'label'], 'bar'], ['==', ['get', 'selected'], true]],
          'barPinSelected',
          ['==', ['get', 'label'], 'bar'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'barPinDisabled',
            ['==', ['get', 'inSun'], true], 'barPin',
            'barPinDark'
          ],
          // RESTAURANT
          ['all', ['==', ['get', 'label'], 'restaurant'], ['==', ['get', 'selected'], true]],
          'restaurantPinSelected',
          ['==', ['get', 'label'], 'restaurant'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'restaurantPinDisabled',
            ['==', ['get', 'inSun'], true], 'restaurantPin',
            'restaurantPinDark'
          ],
          // CAFE
          ['all', ['==', ['get', 'label'], 'cafe'], ['==', ['get', 'selected'], true]],
          'cafePinSelected',
          ['==', ['get', 'label'], 'cafe'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'cafePinDisabled',
            ['==', ['get', 'inSun'], true], 'cafePin',
            'cafePinDark'
          ],
          'basicPin'
        ],
        'icon-size': 0.6,
        'icon-anchor': 'bottom',
        'icon-allow-overlap': true,
        'icon-ignore-placement': true,
        'text-field': ['get', 'name'],
        'text-size': 11,
        'text-anchor': 'top',
        'text-offset': [0, 0.1],
        'text-allow-overlap': false,
        'text-ignore-placement': false,
        'text-optional': true,
      },
      paint: {
        'icon-opacity': 1.0,
        'text-color': '#292929',
        'text-halo-color': '#ffffff',
        'text-halo-width': 1.5,
      }
    });

};

const updateLocales = async () => {
  if (!map) return; //in case user leaves page before map is fully loaded, this prevents error in console
  const bounds = map.getBounds();
  const boundingBoxCoor = {
    sw: bounds.getSouthWest(),
    ne: bounds.getNorthEast()
  }
  await localeStore.getLocaleList(boundingBoxCoor, getLimit());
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

const reloadAllLocales = async () => {
  console.log('reloadAllLocales');

  await updateLocales();
  map.getSource('locale-data').setData(featureCollection.value);
  await getOutlines();
  map.getSource('outlines').setData(outlineCollection.value);
}

const getOutlines = async () => {
  const ids = localeStore.locales.map(locale => locale.localeId);
  await localeStore.getLocaleOutlineList(ids);

  outlineCollection.value = {
    type: "FeatureCollection",
    features: localeStore.outlines
        .filter(locale => locale.outline !== null)
        .map(locale => ({
          type: "Feature",
          geometry: JSON.parse(locale.outline),
          properties: {
            id: locale.id,
            inSun: inSunMap.value[locale.id] ?? null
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

//Load maps -------------------------------------------------------------------------------------
onMounted(async () => {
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
          lightPreset: 'day',
          //lightPreset: 'dusk',
          showTransitLabels: false,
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

  if (userStore.jwt !== null){
    await favoritesStore.getFavorites();
  }

  //One time when the map loads
  // ON LOAD --------------------------------------------------------------------------------------------
  map.on('load', async () => {

    map.setConfigProperty('basemap', 'show3dObjects', false);
    map.setConfigProperty('basemap', 'showAmbientOcclusion', false);

    map.setLight({
      anchor: 'viewport',
      color: 'white',
      intensity: 0,
    });

    await updateLocales();

    const lat = parseFloat(route.query.lat);
    const lng = parseFloat(route.query.lng);
    if (isOutdoorPicker.value && !isNaN(lat) && !isNaN(lng)) {
      map.jumpTo({
        center: [lng, lat],
        zoom: 19
      });
    }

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
      loadIcon(restaurantPinDisabled, 'restaurantPinDisabled'),
      loadIcon(barPinSelected, 'barPinSelected'),
      loadIcon(pubPinSelected, 'pubPinSelected'),
      loadIcon(restaurantPinSelected, 'restaurantPinSelected'),
      loadIcon(starPinSelected, 'starPinSelected'),
      loadIcon(cafePinSelected, 'cafePinSelected')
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
        'fill-color': [
          'case',
          ['==', ['get', 'inSun'], true], 'rgba(255, 180, 0, 0.5)', // Sonne → gelb/orange
          'rgba(30, 60, 120, 0.5)'                                  // Schatten → blau
        ],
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
      layout: {
        'icon-image': [
          'case',
          // FAVORIT
          ['==', ['get', 'isFavorite'], true],
          ['case',
            ['==', ['get', 'selected'], true], 'starPinSelected',
            ['==', ['get', 'inSun'], true], 'starPin',
            'starPinDark'
          ],
          // PUB
          ['all', ['==', ['get', 'label'], 'pub'], ['==', ['get', 'selected'], true]],
          'pubPinSelected',
          ['==', ['get', 'label'], 'pub'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'pubPinDisabled',
            ['==', ['get', 'inSun'], true], 'pubPin',
            'pubPinDark'
          ],
          // BAR
          ['all', ['==', ['get', 'label'], 'bar'], ['==', ['get', 'selected'], true]],
          'barPinSelected',
          ['==', ['get', 'label'], 'bar'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'barPinDisabled',
            ['==', ['get', 'inSun'], true], 'barPin',
            'barPinDark'
          ],
          // RESTAURANT
          ['all', ['==', ['get', 'label'], 'restaurant'], ['==', ['get', 'selected'], true]],
          'restaurantPinSelected',
          ['==', ['get', 'label'], 'restaurant'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'restaurantPinDisabled',
            ['==', ['get', 'inSun'], true], 'restaurantPin',
            'restaurantPinDark'
          ],
          // CAFE
          ['all', ['==', ['get', 'label'], 'cafe'], ['==', ['get', 'selected'], true]],
          'cafePinSelected',
          ['==', ['get', 'label'], 'cafe'],
          ['case',
            ['==', ['get', 'hasOutdoor'], false], 'cafePinDisabled',
            ['==', ['get', 'inSun'], true], 'cafePin',
            'cafePinDark'
          ],
          'basicPin'
        ],
        'icon-size': 0.6,
        'icon-anchor': 'bottom',
        'icon-allow-overlap': true,
        'icon-ignore-placement': true,

        'text-field': ['get', 'name'],
        'text-size': 11,
        'text-anchor': 'top',
        'text-offset': [0, 0.1],  // leicht unter dem Icon
        'text-allow-overlap': false,
        'text-ignore-placement': false,
        'text-optional': true,
      },
      paint: {
        'icon-opacity': 1.0,
        'text-color': '#292929',
        'text-halo-color': '#ffffff',
        'text-halo-width': 1.5,
      }
    });

    await new Promise(resolve => map.once('idle', resolve));

    // SHADE - MAP --------------------------------------------------------------------------------------------
    shadeMap = new ShadeMap({
      apiKey: import.meta.env.VITE_SHADEMAP_TOKEN,
      date: testDate.value, //new Date(), TODO: change to new date again testDate just testing
      color: 'rgb(4,23,57)',
      opacity: 0.5,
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

    moveMarkersToTop();

    shadeMap.on('idle', async () => {

      moveMarkersToTop();


      const currentZoom = map.getZoom();

      // Unter Zoom 15 keine Berechnung – Gebäudedaten zu ungenau
      if (currentZoom < 15) {
        localeStore.locales.forEach(locale => {
          inSunMap.value[locale.localeId] = null;
        });
        buildFeatureCollection();
        map.getSource('locale-data').setData(featureCollection.value);
        return;
      }

      const mapCanvas = map.getCanvas();
      const rect = mapCanvas.getBoundingClientRect();

      for (const locale of localeStore.locales) {
        const outlineData = localeStore.outlines.find(o => o.id === locale.localeId);
        const coordToCheck = (outlineData?.centerLat && outlineData?.centerLng)
            ? { lat: outlineData.centerLat, lng: outlineData.centerLng }
            : { lat: locale.location.lat, lng: locale.location.lng };

        const point = map.project([coordToCheck.lng, coordToCheck.lat]);
        const x = Math.round(point.x + rect.left);
        const y = Math.round(point.y + rect.top);

        const inTheSun = await shadeMap.isPositionInSun(x, y);
        inSunMap.value[locale.localeId] = inTheSun;
      }

      featureCollection.value.features.forEach(f => {
        f.properties.inSun = inSunMap.value[f.properties.localeId] ?? null;
      });
      map.getSource('locale-data').setData(featureCollection.value);

      outlineCollection.value.features.forEach(f => {
        f.properties.inSun = inSunMap.value[f.properties.id] ?? null;
      });
      map.getSource('outlines').setData(outlineCollection.value);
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
  geolocate = new mapboxgl.GeolocateControl({
    positionOptions: {
      enableHighAccuracy: true
    },
    trackUserLocation: true,
    showUserHeading: true
  });

  //POSITION LOCATION BUTTON
  map.addControl(geolocate, 'bottom-right');


  map.on('mouseenter', 'locales', () => {
    map.getCanvas().style.cursor = 'pointer';
  });

  map.on('mouseleave', 'locales', () => {
    map.getCanvas().style.cursor = '';
  });

  //show LocaleDetails when clicking on locale symbol on map
  let clickedOnLocale = false;

  // MAP CLICK --------------------------------------------------------------------------------------------
  map.on('click', 'locales', (e) => {
    clickedOnLocale = true;

    const localeId = e.features[0].properties.localeId;

    const locale = localeStore.locales.find(l => l.localeId === localeId);

    localeStore.setSelectedLocale(locale);

    localeStore.setSearchTerm(locale.name);

    showLocaleDetails.value = true;

    selectedLocaleId.value = localeId;
    buildFeatureCollection();
    map.getSource('locale-data').setData(featureCollection.value);

    searchInput.value = null;
    nextTick(() => {
      searchInput.value = locale.name;
    })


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
    selectedLocaleId.value = null;
    buildFeatureCollection();
    map.getSource('locale-data').setData(featureCollection.value);
    console.log(searchInput.value, 'before null')
    searchInput.value = null;
    console.log(searchInput.value);
    showLocaleDetails.value = false;
    showList.value = false; //close the localelist when moving the map
  });


  // MOVE - MAP ------------------------------------------------------------------------------------------
  map.on('moveend', async () => {

    zoomTooLow.value = map.getZoom() < 15;

    const bounds = map.getBounds();
    currentBounds.value = {
      sw: bounds.getSouthWest(),
      ne: bounds.getNorthEast()
    };



    console.log(currentBounds.value);

    const categories = ['restaurant', 'cafe', 'bar', 'pub'];

    if (currentCategory.value === 'favorites') {
      buildFeatureCollection();

    } else if (categories.includes(currentCategory.value)) { //currentCategory is emitted from searchbar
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

    moveMarkersToTop();
  });


});

const userProfil = () => {
  if (userStore.jwt === null) {
    router.push({ name: 'login' });
    return;
  } else {
    router.push({name: 'lieblingsLokale'});
  }
};


const handleLocaleSelected = (locale) => {
  map.flyTo({
    center: [locale.location.lng, locale.location.lat],
    zoom: 17,
    duration: 800
  });
  showLocaleDetails.value = true;
  showList.value = false;
  searchInput.value = locale.name;
  selectedLocaleId.value = locale.localeId;
  buildFeatureCollection();
  map.getSource('locale-data').setData(featureCollection.value);
};

const closeDetails = () => {
  showLocaleDetails.value = false;
  selectedLocaleId.value = null;
  buildFeatureCollection();
  if (map) {
    map.getSource('locale-data').setData(featureCollection.value);
  }
}

function cancelOutdoorPicker() {
  outdoorAreaStore.coordinates = [];
  router.push({ path: '/map' });
}


watch(isOutdoorPicker, (val) => {
  if (!val && localeStore.selectedLocale) {
    showLocaleDetails.value = true;
    selectedLocaleId.value = localeStore.selectedLocale.localeId;
    buildFeatureCollection();
    if (map) map.getSource('locale-data')?.setData(featureCollection.value);
  }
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
            @reloadLocales="reloadAllLocales"
            @inputValue="handleInputValue"
            @closeDetails="closeDetails"
            @updateShowList="showList = $event"
            :inputValue="searchInput"
            :showDetails="showLocaleDetails"
            :showList="showList"
            :inSunMap="inSunMap"/>

      </div>
      <div class="searchOverlayUser">
        <button  class="btn btn-transparent user-profile-btn" @click="userProfil"><img class="userProfil" src="@/assets/downloadIcons/person-circle-outline.png"></button>
      </div>
    </div>

    <SidePanel
        v-if="!isPicker || (isOutdoorPicker && showLocaleDetails)"
        :showDetails="showLocaleDetails"
        :showList="showList"
        :inSunMap="inSunMap"
        @setInput="searchInput = $event"
        @localeSelected="handleLocaleSelected"
        @zoomTo="({ lat, lng }) => map.flyTo({ center: [lng, lat], zoom: 19, duration: 800 })"
        @refreshMap="() => { buildFeatureCollection(); map.getSource('locale-data').setData(featureCollection.value); }"
    />

    <!-- Pin for both Picker Modi -->
    <div v-if="isPicker" class="pin">📍</div>

    <!-- Normal Picker Button (for user Pins) -->
    <div v-if="isPicker && !isOutdoorPicker" class="confirm-btn">
      <button class="btn btn-primary w-100" @click="confirmLocation">
        Standort bestätigen
      </button>
    </div>

    <!-- Outdoor Picker Buttons --------------------------------------->
    <div v-if="isOutdoorPicker" class="picker-buttons">
      <div class="d-flex align-items-center gap-3">
        <div class="circleImg"><img :src="basicPin" class="imgPolygonDraw" /></div>
        <div class="d-flex flex-column">
          <div><h5>Koordinate erfassen</h5></div>
          <div><p class="info-text">Der Pin markiert deinen aktuellen Punkt für das Polygon</p></div>
        </div>
      </div>

      <!-- Collapsable Info -->
      <div class="info-toggle" @click="infoOpen = !infoOpen">
        <img :src="infoIcon" class="infoImg"/>
        <span>{{ infoOpen ? 'Info ausblenden' : 'Info anzeigen' }}</span>
        <span class="material-symbols-rounded blackIcon">{{ infoOpen ? 'expand_less' : 'expand_more' }}</span>
      </div>

      <div v-if="infoOpen" class="d-flex gap-2 info-container">
        <div><img :src="infoIcon" class="infoImg"/></div>
        <div class="d-flex flex-column">
          <div><p class="bold-p"><b>Karte verschieben, um weitere Punkte anzugeben.</b></p></div>
          <div><p class="info-text">Jeder bestätigte Punkt wird mit einer Linie verbunden.</p></div>
        </div>
      </div>

      <button class="d-flex align-items-center justify-content-center gap-2 mt-2 btn btn-drawPolygon text-white w-100 mb-2" @click="confirmCoordinate">
        <span class="material-symbols-rounded">check</span>
        Koordinate bestätigen
      </button>

      <!-- Buttons: Row auf Desktop, Column auf Mobile -->
      <div class="d-flex action-buttons w-100 justify-content-between">
        <button
            class="btn btn-drawPolygon outline text-red w-auto mb-2 d-flex gap-2 align-items-center justify-content-center"
            :disabled="outdoorAreaStore.coordinates.length === 0"
            @click="removeCoordinate">
          <span class="material-symbols-rounded redIcon">delete</span>
          Letzte Koordinate löschen
        </button>
        <button
            class="btn btn-drawPolygon outline w-auto mb-2 d-flex gap-2 align-items-center justify-content-center"
            :disabled="outdoorAreaStore.coordinates.length < 3"
            @click="finish">
          <span class="material-symbols-rounded blackIcon">flag</span>
          Fertig
        </button>
      </div>

      <div>
        <button @click="cancelOutdoorPicker" class="btn btn-drawPolygon outline w-100 d-flex align-items-center justify-content-center">
          <span class="material-symbols-rounded blackIcon">close</span>
          Aktivität abbrechen
        </button>
      </div>
    </div>

    <!-- Admin Buttons -->
    <div v-if="isAdminReview" class="admin-buttons">
      <div class="d-flex align-items-center gap-3 mb-3">
        <div class="circleImg">
          <span class="material-symbols-rounded" style="color: #FF6D00; font-size: 30px;">rate_review</span>
        </div>
        <div class="d-flex flex-column">
          <h5>Außenbereich prüfen</h5>
          <p class="info-text">Bestätige oder verwirf den eingezeichneten Bereich</p>
        </div>
      </div>

      <button class="d-flex align-items-center justify-content-center gap-2 mt-2 btn btn-drawPolygon text-white w-100 mb-2" @click="approve">
        <span class="material-symbols-rounded">check_circle</span>
        Bestätigen
      </button>

      <div class="d-flex action-buttons w-100 justify-content-between">
        <button
            class="btn btn-drawPolygon outline text-red w-auto mb-2 d-flex gap-2 align-items-center justify-content-center"
            @click="reject">
          <span class="material-symbols-rounded redIcon">cancel</span>
          Verwerfen
        </button>
        <button
            class="btn btn-drawPolygon outline w-auto mb-2 d-flex gap-2 align-items-center justify-content-center"
            @click="router.push('/admin')">
          <span class="material-symbols-rounded blackIcon">list</span>
          Zurück zur Liste
        </button>
      </div>
    </div>

    <div v-if="zoomTooLow && !isPicker" class="zoom-hint">
      <span class="material-symbols-rounded">zoom_in</span>
      Zoomen für Sonnenstatus
    </div>


    <div class="searchOverlayUser">
      <button class="btn btn-transparent" @click.stop="showUserMenu = !showUserMenu">
        <img class="userProfil" src="@/assets/downloadIcons/person-circle-outline.png">
      </button>

      <div v-if="showUserMenu" class="user-menu" @click.stop>
        <!-- Nicht eingeloggt -->
        <template v-if="userStore.jwt === null">
          <button class="btn user-menu-btn w-100" @click="router.push({ name: 'login' }); showUserMenu = false">
            Einloggen
          </button>
        </template>

        <!-- Eingeloggt als Admin -->
        <template v-else-if="userStore.role === 'ROLE_ADMIN'">
          <button class="btn user-menu-btn w-100" @click="router.push({ name: 'admin' }); showUserMenu = false">
            Außenbereich bestätigen
          </button>
          <button class="btn user-menu-btn w-100 d-flex align-items-center ml-2" @click="userStore.logout(); showUserMenu = false">
            <span class="material-symbols-rounded">logout</span>
            Abmelden
          </button>
        </template>

        <!-- Eingeloggt als normaler User -->
        <template v-else>
          <button class="btn user-menu-btn w-100" @click="router.push({ name: 'lieblingsLokale' }); showUserMenu = false">
            Meine Favoriten
          </button>
          <button class="btn user-menu-btn w-100 d-flex align-items-center ml-2" @click="userStore.logout(); showUserMenu = false; router.push('/map')">
            <span class="material-symbols-rounded">logout</span>
            Abmelden
          </button>
        </template>

      </div>
    </div>
<!--TODO: just for testing
    <div v-if="!isPicker" class="time-picker-debug">
      <input
          type="datetime-local"
          @change="e => {
      testDate.value = new Date(e.target.value);
      shadeMap?.setDate(testDate.value);
    }"
      />
    </div>-->
  </div>

  <SunSlider/>
</template>

<style scoped>

.user-menu-btn .material-symbols-rounded {
  font-size: 18px;
  color: #292929; /* schwarz statt weiß */
}

.user-menu {
  position: absolute;
  right: 1rem;
  top: 55px;
  background-color: rgba(255, 255, 255, 0.89);;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.15);
  padding: 8px;
  z-index: 20;
  min-width: 180px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-menu-btn {
  text-align: left;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 0.9rem;
  color: #292929;
  white-space: nowrap;
}

.user-menu-btn:hover {
  background-color: #f5f5f5;
}

.zoom-hint {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0,0,0,0.7);
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  z-index: 10;
  pointer-events: none;
}

.time-picker-debug {
  position: absolute;
  bottom: 10px;
  right: 10px;
  z-index: 10;
  background: white;
  padding: 0.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.material-symbols-rounded {
  font-size: 18px;
  color: #ffffff;
}

.redIcon{
  color: #c20000;

}
.blackIcon{
  color: #000000;

}

.btn-drawPolygon{
  border-radius: 0.5rem;
  background-color: rgba(255, 109, 0, 0.8);
  padding: 0.8rem 2rem;
  color: #000000;
  &:hover{
    background-color: rgb(255, 109, 0);

  }

}

.info-toggle {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  margin-top: 0.75rem;
  font-size: 0.85rem;
  color: #515151;
}

.outline{
  background-color: rgba(255, 109, 0, 0);
  border: 1px solid rgba(128, 128, 128, 0.2);
  &:hover{
    background-color: rgba(128, 128, 128, 0.2);
  }
}

.text-red{
  color: #c20000;
}

.text-white{
  color: #ffffff;
}



.info-text{
  color: #515151;
  margin-bottom: 0;
}

.bold-p{
  margin-bottom: 0.2rem;
}
.info-container{
  background-color: rgba(255, 109, 0, 0.12);
  border: 1px solid rgba(128, 128, 128, 0.2);
  padding: 1rem;
  border-radius: 0.5rem;
  margin-top: 1rem;
}
.infoImg{
  height: 18px;
}
.circleImg{
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 5px;
  background-color: rgba(255, 109, 0, 0.33);
  border-radius: 50px;
  width: 50px;
}

.imgPolygonDraw{
  height: 40px;
}

.searchOverlay {
  position: absolute;
  top: 15px;
  left: 2rem;
  z-index: 10;
  max-width: 530px;
  width: calc(100% - 5rem);
}


.searchOverlayUser {
  position: absolute;
  top: 20px;
  right: 2rem;
  left: unset;
  transform: none;
  z-index: 10;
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
    bottom: 5rem;
    left: 2rem;
    right: 10px;
    max-width: 32rem;
    background-color: rgb(255, 255, 255);
    padding: 2rem 2rem;
    border-radius: 2rem;
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
    z-index: 1;
  }

  .confirm-btn {
    position: absolute;
    bottom: 20px;
    left: 10px;
    right: 10px;
    z-index: 1;
  }

.admin-buttons {
  position: absolute;
  bottom: 5rem;
  left: 2rem;
  right: 10px;
  max-width: 30rem;
  background-color: rgb(255, 255, 255);
  padding: 2rem 2rem;
  border-radius: 2rem;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  z-index: 1;
}


@media (max-width: 767px) {
  .searchOverlay {
    left: 0.5rem;
    width: calc(100% - 5rem);
  }

  .searchOverlayUser {
    top: 15px;
    right: 0rem;
    left: unset;
    transform: none;
    width: auto;
  }

  .picker-buttons {
    bottom: 1rem;
    left: 0.5rem;
    right: 0.5rem;
    max-width: 100%;
    padding: 1rem;
    border-radius: 1rem;
    max-height: 80vh;
    overflow-y: auto;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons button {
    width: 100% !important;
  }

  .admin-buttons {
    bottom: 1rem;
    left: 0.5rem;
    right: 0.5rem;
    max-width: 100%;
    padding: 1rem;
    border-radius: 1rem;
    max-height: 80vh;
    overflow-y: auto;
  }

  .admin-buttons .action-buttons {
    flex-direction: column;
  }

  .admin-buttons .action-buttons button {
    width: 100% !important;
  }
}

</style>