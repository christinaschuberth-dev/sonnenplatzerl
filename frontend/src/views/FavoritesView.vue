<script setup>

  import FavoritesCard from "@/components/FavoritesCard.vue";
  import {useFavoritesStore} from "@/stores/favoritesStore.js";
  import {onMounted} from "vue";
  import {useUserStore} from "@/stores/user.js";
  import router from "@/router/index.js";

  const favoritesStore = useFavoritesStore();
  const userStore = useUserStore();

  onMounted(async () => {
    await favoritesStore.getFavorites();
    await favoritesStore.getPins();
  })

  function logout() {
    userStore.logout();
    router.push('/map');
  }

</script>

<template>
  <div>
    <button class="logout-btn btn btn-primary mb-3 w-20" @click="logout">Abmelden</button>
    <FavoritesCard category="Eigene Pins" :items="favoritesStore.pins" />
    <FavoritesCard category="Lokale" :items="favoritesStore.favorites" />
  </div>
</template>

<style scoped>

</style>