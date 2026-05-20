<script setup>
import {useLocaleStore} from "@/stores/locale.js";

const localeStore = useLocaleStore();
const props = defineProps(['boundingBox']);
const emit = defineEmits(['localesUpdated', 'category']);



const filterByCategory = async (category) => {
  console.log(props.boundingBox);
  await localeStore.getLocaleListFromCategory(props.boundingBox, category);
  emit('localesUpdated');
  emit('category', category);
}
</script>

<template>
  <div class="d-flex gap-1 mt-2">
    <button class="btn btn-filter" @click="filterByCategory('restaurant')" > <img class="filterImg" src="@/assets/downloadIcons/lunch.png"> Restaurant</button>
    <button class="btn btn-filter align-items-center" @click="filterByCategory('pub')"><img class="filterImg" src="@/assets/downloadIcons/beer-mug.png">Pub</button>
    <button class="btn btn-filter" @click="filterByCategory('cafe')"> <img class="filterImg" src="@/assets/downloadIcons/coffee-beans.png"> Cafè</button>
    <button class="btn btn-filter" @click="filterByCategory('bar')"><img class="filterImg" src="@/assets/downloadIcons/martini.png">Bar</button>
    <button class="btn btn-filter" @click="" ><img class="filterImg" src="@/assets/downloadIcons/star.png">Lieblinge</button>
  </div>


</template>

<style scoped>
</style>