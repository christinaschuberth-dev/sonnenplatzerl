<script setup>
import {useLocaleStore} from "@/stores/locale.js";
import {useUserStore} from "@/stores/user.js";
import {useRouter} from "vue-router";
import {useFavoritesStore} from "@/stores/favoritesStore.js";

const localeStore = useLocaleStore();
const userStore = useUserStore();
const favoritesStore = useFavoritesStore();
const props = defineProps(['boundingBox']);
const emit = defineEmits(['localesUpdated', 'category']);
const router = useRouter();




const filterByCategory = async (category) => {
  console.log(props.boundingBox);
  await localeStore.getLocaleListFromCategory(props.boundingBox, category);
  emit('localesUpdated');
  emit('category', category);
}

const loggedIn = async () => {
  if (userStore.jwt === null) {
    router.push({ name: 'login' });
    return;
  }
  await favoritesStore.getFavorites();
  localeStore.locales = favoritesStore.favorites;
  emit('category', 'favorites');
  emit('localesUpdated');
}


</script>

<template>
  <div class="d-flex gap-2 mt-2 flex-wrap">
    <button class="btn btn-filter" @click="filterByCategory('restaurant')" > <img class="filterImg" src="@/assets/downloadIcons/lunch.png"> Restaurant</button>
    <button class="btn btn-filter align-items-center" @click="filterByCategory('pub')"><img class="filterImg" src="@/assets/downloadIcons/beer-mug.png">Pub</button>
    <button class="btn btn-filter" @click="filterByCategory('cafe')"> <img class="filterImg" src="@/assets/downloadIcons/coffee-beans.png"> Cafè</button>
    <button class="btn btn-filter" @click="filterByCategory('bar')"><img class="filterImg" src="@/assets/downloadIcons/martini.png">Bar</button>
    <button class="btn btn-filter" @click="loggedIn" ><img class="filterImg" src="@/assets/downloadIcons/star.png">Lieblinge</button>
  </div>


</template>

<style scoped>
.d-flex {
  display: flex !important;
  flex-wrap: nowrap !important;
  gap: 6px;
}

.btn-filter {
  white-space: nowrap;
  flex-shrink: 0;
}
</style>