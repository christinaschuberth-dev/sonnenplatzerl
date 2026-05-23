<script setup>

  import FavoritesCard from "@/components/FavoritesCard.vue";
  import {useFavoritesStore} from "@/stores/favoritesStore.js";
  import {onMounted} from "vue";
  import GoBackArrow from "@/components/GoBackArrow.vue";
  import LogOutButton from "@/components/LogOutButton.vue";

  const favoritesStore = useFavoritesStore();

  onMounted(async () => {
    await favoritesStore.getFavorites();
    await favoritesStore.getPins();
  })

</script>

<template>
  <div>
    <div class="btn-area">
      <GoBackArrow></GoBackArrow>
      <LogOutButton></LogOutButton>
    </div>
    <FavoritesCard category="Eigene Pins" :items="favoritesStore.pins" />
    <FavoritesCard category="Lokale" :items="favoritesStore.favorites" />
  </div>
</template>

<style scoped>

  button {
    margin: 0 !important;
  }
  .btn-area {
    display: flex;
    justify-content: space-between;
    padding: 0.8rem 0.8rem 0 0.8rem;
    position: sticky;
    top: 0;
    background-color: white;
    z-index: 1;
    height: fit-content;
  }

</style>