<script setup>
  import FavoritesElement from "@/components/FavoritesElement.vue";

  const props = defineProps(['category']);
  let favoritesPerCategory = ['test'];

  if(props.category === 'Eigene Pins') {
    favoritesPerCategory.push('Mein Pin'); //TODO: Lokale aus DB
  } else if (props.category === 'Cafés') {
    favoritesPerCategory.push('Mein Café');
  } else if (props.category === 'Bars') {
    favoritesPerCategory.push('Meine Bar');
  } else if (props.category === 'Restaurants') {
    favoritesPerCategory.push('MeinRestaurant');
  } else if (props.category === 'Pubs') {
    favoritesPerCategory.push('Mein Pub');
  }
</script>

<template>
  <div class="card">
    <h2>{{ props.category }}</h2>
    <FavoritesElement v-for="item in favoritesPerCategory" :key="item" :item="item"></FavoritesElement>
  </div>
</template>

<style scoped>
  h2{
    font-size: 1.7rem;
    font-weight: bold;
  }

</style>