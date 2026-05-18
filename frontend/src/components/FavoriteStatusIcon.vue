<script setup>
import { onMounted } from 'vue'
import { useFavoritesStore} from '@/stores/favoritesStore.js'

  const props = defineProps(['localeId']);
  const favoritesStore = useFavoritesStore();

  onMounted(async () => {
    await favoritesStore.checkIfFavorite(props.localeId)
  });
</script>

<template>
  <img class= "favorite-status-icon" v-if="favoritesStore.isFavorite === false" src="@/assets/favoriteIcon.svg" alt="Symbol zum Favoriten Hinzufügen">
  <img class= "favorite-status-icon" v-else-if="favoritesStore.isFavorite === true" src="@/assets/brokenHeartIcon.svg" alt="Symbol zum Favoriten entfernen">
</template>

<style scoped>
  .favorite-status-icon {
    width: 35px;
    height: auto;
    position: absolute;
    right: 0.8rem;
    top: 0.8rem;
  }
</style>