<script setup>
import { onMounted } from 'vue'
import { useFavoritesStore} from '@/stores/favoritesStore.js';
import { useUserStore } from '@/stores/user.js';

const props = defineProps(['localeId']);
const favoritesStore = useFavoritesStore();
const userStore = useUserStore();

const emit = defineEmits(['change']);

  onMounted(async () => {
    if (!props.localeId || userStore.jwt === null) {
      return;
    }
    await favoritesStore.checkIfFavorite(props.localeId)
  });

async function toggleFavorite() {
  emit('change');
  /*if (favoritesStore.isFavorite) {
    await favoritesStore.removeFavorite(props.localeId)
  } else {
    await favoritesStore.addFavorite(props.localeId)
  }
  console.log('Lokal ist Favorit: ', favoritesStore.isFavorite);*/
}
</script>

<template>
  <img
      class= "favorite-status-icon"
      v-if="favoritesStore.isFavorite === false"
      src="@/assets/icons/heartEmpty.png"
      alt="Symbol zum Favoriten Hinzufügen"
      @click="toggleFavorite"
  >
  <img
      class= "favorite-status-icon"
      v-else-if="favoritesStore.isFavorite === true"
      src="@/assets/icons/heartFull.png"
      alt="Symbol zum Favoriten entfernen"
      @click="toggleFavorite"
  >
</template>

<style scoped>
  .favorite-status-icon {
    width: 25px;
    height: 25px;
    &:hover{
      cursor: pointer;
    }
  }
</style>