<script setup>
  let localeIsFavorite;

  //TODO: mit if-statement checken ob locale als favorit von user gespeichert ist.
  localeIsFavorite = true; //testing
</script>

<template>
  <img class= "favorite-status-icon" v-if="localeIsFavorite === false" src="@/assets/favoriteIcon.svg" alt="Symbol zum Favoriten Hinzufügen">
  <img class= "favorite-status-icon" v-else-if="localeIsFavorite === true" src="@/assets/brokenHeartIcon.svg" alt="Symbol zum Favoriten entfernen">
</template>

<style scoped>
  .favorite-status-icon {
    width: 35px;
    height: auto;
    position: absolute;
    right: 0.5rem;
    top: 0.5rem;
  }

</style>