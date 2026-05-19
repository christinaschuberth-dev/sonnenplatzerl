<script setup>

  import FavoritesCard from "@/components/FavoritesCard.vue";
  import {useFavoritesStore} from "@/stores/favoritesStore.js";
  import {onMounted} from "vue";

  const favoritesStore = useFavoritesStore();

  onMounted(async () => {
    await favoritesStore.getFavorites();
  })


</script>

<template>
  <div>
    <FavoritesCard category="Eigene Pins" :items="[]" /> <!-- TODO: eigene Pins -->
    <FavoritesCard category="Lokale" :items="favoritesStore.favorites" />
  </div>
</template>

<style scoped>

</style>