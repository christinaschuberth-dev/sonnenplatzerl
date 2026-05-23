<script setup>
import { onMounted } from 'vue'
import { useFavoritesStore} from '@/stores/favoritesStore.js';
import { useUserStore } from '@/stores/user.js';

const props = defineProps(['localeId']);
const favoritesStore = useFavoritesStore();
const userStore = useUserStore();

const emit = defineEmits(['change', 'refreshMap']);

  onMounted(async () => {
    if (!props.localeId || userStore.jwt === null) {
      return;
    }
    await favoritesStore.checkIfFavorite(props.localeId)
  });

async function toggleFavorite() {
  if (favoritesStore.isFavorite(props.localeId)) {
    await favoritesStore.removeFavorite(props.localeId)
  } else {
    await favoritesStore.addFavorite(props.localeId)
  }
  console.log('Lokal ist Favorit: ', favoritesStore.isFavorite);
  //emit('refreshMap');
  emit('change');

}
</script>

<template>
  <img
      class="favorite-status-icon"
      v-if="!favoritesStore.isFavorite(props.localeId)"
      src="@/assets/icons/heartEmpty.png"
      alt="Symbol zum Favoriten Hinzufügen"
      @click="toggleFavorite"
  >
  <img
      class="favorite-status-icon"
      v-else-if="favoritesStore.isFavorite(props.localeId)"
      src="@/assets/icons/heartFull.png"
      alt="Symbol zum Favoriten entfernen"
      @click="toggleFavorite"
  >
</template>

<style scoped>
  .favorite-status-icon {
    width: 30px;
    height: 30px;
    &:hover{
      cursor: pointer;
    }
  }
</style>