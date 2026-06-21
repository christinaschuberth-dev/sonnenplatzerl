<script setup>
  import GoogleMapsButton from "@/components/GoogleMapsButton.vue";
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import { useWeatherStore } from "@/stores/weatherStore.js";
  import { useLocaleStore } from '@/stores/locale.js'
  import { useUserStore } from "@/stores/user.js";
  import AddOutsideAreaButton from "@/components/AddOutsideAreaButton.vue";
  import FavoriteStatusIcon from "@/components/FavoriteStatusIcon.vue";
  import {computed, ref} from "vue";
  import { useRoute, useRouter } from 'vue-router';
  import { useFavoritesStore } from "@/stores/favoritesStore.js";
  import { getCategoryName } from '@/utils/categoryHelper.js'
  import { formatAddress } from "@/utils/addressHelper.js";
  import { getCuisineName } from '@/utils/cuisineHelper.js';

  const props = defineProps({
    inSunMap: {
      type: Object,
      default: () => ({})
    }
  });

  const emit = defineEmits(['zoomTo', 'refreshMap']);


  const localeStore = useLocaleStore();
  const userStore = useUserStore();
  const favoritesStore = useFavoritesStore();
  const router = useRouter();

  const locale = computed(() => localeStore.selectedLocale);

  // inSun: true/false from Map, or null if not yet calculated
  const inSun = computed(() => {
    if (!locale.value) return null;
    const val = props.inSunMap[locale.value.localeId];
    return val ?? null;
  });

  const category = computed(() => locale.value?.category?.name ?? locale.value?.categoryName ?? '');

  function notNull(value) {
    return value && value !== null && value !== undefined;
  }

  const favAccess = async () => {
    if (userStore.jwt === null) {
      router.push({ name: 'login' });
      return;
    }
    emit('refreshMap');
  };
</script>

<template>
  <div class="locale-details-wrapper">
    <div class="card">
      <div class="card-body">

        <div class="d-flex justify-content-between align-items-start m-0 mb-2">
          <h3 class=" pe-2"> {{locale.name }}</h3>
          <FavoriteStatusIcon
              @change="favAccess"
              @refreshMap="locale.localeId"
              :localeId="locale.localeId"/>
        </div>
         <div class="d-flex gap-2 align-items-center">
            <SunStatusIcon
                v-if="locale && category"
                :category="category"
                :inSun="inSun"
                :hasOutdoor="locale.outdoorSeating ?? false"
            />
            <h6 class="card-title">{{ getCategoryName(locale.category.name) }}</h6>
          </div>


        <p class="locale-data ps-3 mt-4">
          {{ formatAddress(locale.streetname, locale.postcode, locale.city) }}
        </p>

        <div class="locale-data-box ps-3">
          <ul class="list-inline mb-1">
            <li class="list-inline-item" v-if="locale.outdoorSeating">Außenbereich</li>
            <li class="list-inline-item" v-if="locale.cuisine">{{ getCuisineName(locale.cuisine) }}</li>
            <li class="list-inline-item" v-if="locale.wheelchair">Barrierefrei</li>
          </ul>
        </div>

        <div>
          <ul>
            <li class="list-link-item ps-3"  v-if="locale.websiteLink">
              <svg xmlns="http://www.w3.org/2000/svg" height="15px" viewBox="0 -960 960 960" width="15px" fill="black">
                <path d="M324-111.5Q251-143 197-197t-85.5-127Q80-397 80-480t31.5-156Q143-709 197-763t127-85.5Q397-880 480-880t156 31.5Q709-817 763-763t85.5 127Q880-563 880-480t-31.5 156Q817-251 763-197t-127 85.5Q563-80 480-80t-156-31.5ZM440-162v-78q-33 0-56.5-23.5T360-320v-40L168-552q-3 18-5.5 36t-2.5 36q0 121 79.5 212T440-162Zm276-102q41-45 62.5-100.5T800-480q0-98-54.5-179T600-776v16q0 33-23.5 56.5T520-680h-80v80q0 17-11.5 28.5T400-560h-80v80h240q17 0 28.5 11.5T600-440v120h40q26 0 47 15.5t29 40.5Z"/>
              </svg>
              <a class="ps-2" :href="locale.websiteLink" target="_blank">zur Website</a>
            </li>
          </ul>
        </div>

        <div class="d-flex button-container justify-content-between">
          <GoogleMapsButton :lat="locale.location.lat" :lon="locale.location.lng" class="route-button"/>
          <AddOutsideAreaButton
              :localeId="locale.localeId"
              :hasOutdoor="locale.outdoorSeating ?? false"
              :localeLat="locale.location.lat"
              :localeLng="locale.location.lng"
              @zoomTo="emit('zoomTo', $event)"/>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>

ul { padding-left: 0; }
li { gap: 0; margin-right: 0 !important; }

.button-container{
  height: 2rem;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.card-title {
  margin: 0;
}

.list-inline-item + .list-inline-item::before {
  content: "•";
  margin: 1px 1px;
}

.list-link-item { list-style-type: none; }

li, li a, .locale-data, .locale-data-box .list-inline-item {
  color: #292929 !important;
  text-decoration-thickness: 1px;
  font-size: 0.7rem;
  margin: 0;
}

a:hover { color: #FF6D00; }

.locale-details-wrapper {
  width: 100%;
}
</style>