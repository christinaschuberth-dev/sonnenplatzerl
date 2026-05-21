<script setup>
  import GoogleMapsButton from "@/components/GoogleMapsButton.vue";
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import { useWeatherStore } from "@/stores/weatherStore.js";
  import { useLocaleStore } from '@/stores/locale.js'
  import {useUserStore} from "@/stores/user.js";
  import AddOutsideAreaButton from "@/components/AddOutsideAreaButton.vue";
  import FavoriteStatusIcon from "@/components/FavoriteStatusIcon.vue";
  import {computed, ref} from "vue";
  import { useRoute, useRouter } from 'vue-router';
  import {useFavoritesStore} from "@/stores/favoritesStore.js";


  const weatherStore = useWeatherStore();
  const localeStore = useLocaleStore();
  const userStore = useUserStore();
  const favoritesStore = useFavoritesStore();
  const router = useRouter();

  const isFavorite = ref(false);
  const locale = computed(() => localeStore.selectedLocale)

  function notNull(value) {
    return value && value !== null && value !== undefined
  } //if value is not null and not undefined, return true

  const favAccess = async () => {
    if (userStore.jwt === null) {
      router.push({ name: 'login' });
      return;
    }
    if (favoritesStore.isFavorite) {
      await favoritesStore.removeFavorite(locale.value.localeId);
    } else {
      await favoritesStore.addFavorite(locale.value.localeId);
    }
  }
</script>

<template>
  <div class="locale-details-wrapper">
    <div class="card">
      <div class="card-body">
        <h5 class="card-title">{{ locale.name }}</h5>
        <p>
          <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
          {{ locale.categoryName }}
        </p>
        <p class="locale-data">
          <span v-if="notNull(locale.streetname)">{{ locale.streetname }}, </span>
          <span v-if="notNull(locale.postcode)">{{ locale.postcode }} </span>
          <span v-if="notNull(locale.city)">{{ ' ' }}{{ locale.city }}</span>
        </p>
        <div class="locale-data-box">
          <ul class="list-inline">
            <li class="list-inline-item" v-if="locale.outdoorSeating">
              Außenbereich
            </li>
            <li class="list-inline-item" v-if="locale.cuisine">
              {{ locale.cuisine }}
            </li>
            <li class="list-inline-item" v-if="locale.wheelchair">
              Barrierefrei
            </li>
          </ul>
        </div>
        <div>
          <ul>
            <li class="list-link-item" v-if="locale.websiteLink">
              <svg xmlns="http://www.w3.org/2000/svg" height="15px" viewBox="0 -960 960 960" width="15px" fill="black">
                <path d="M324-111.5Q251-143 197-197t-85.5-127Q80-397 80-480t31.5-156Q143-709 197-763t127-85.5Q397-880 480-880t156 31.5Q709-817 763-763t85.5 127Q880-563 880-480t-31.5 156Q817-251 763-197t-127 85.5Q563-80 480-80t-156-31.5ZM440-162v-78q-33 0-56.5-23.5T360-320v-40L168-552q-3 18-5.5 36t-2.5 36q0 121 79.5 212T440-162Zm276-102q41-45 62.5-100.5T800-480q0-98-54.5-179T600-776v16q0 33-23.5 56.5T520-680h-80v80q0 17-11.5 28.5T400-560h-80v80h240q17 0 28.5 11.5T600-440v120h40q26 0 47 15.5t29 40.5Z"/>
              </svg>
              <a :href="locale.websiteLink" target="_blank">zur Website</a>
            </li>
          </ul>
        </div>
        <GoogleMapsButton :lat="locale.location.lat" :lon="locale.location.lng" class="route-button"/>
        <AddOutsideAreaButton :localeId="locale.localeId"/>
        <FavoriteStatusIcon @change="favAccess" :localeId="locale.localeId"></FavoriteStatusIcon>
      </div>
    </div>
  </div>
</template>

<style scoped>



ul {
  padding-left: 0;
}

li {
  gap: 0;
  margin-right: 0 !important;
}

.list-inline-item + .list-inline-item::before {
  content: "•";
  margin: 1px 1px;
}

.list-link-item {
  list-style-type: none;
}

li, li a, .locale-data, .locale-data-box .list-inline-item{
  color: #292929 !important;
  text-decoration-thickness: 1px;
  font-size: 0.7rem;
  margin:0;
}

.sun-status-icon {
  width: 25px;
}

a:hover {
  color: #FF6D00;
}

.locale-details-wrapper {
  width: 100%;
}
</style>