<script setup>
  import FavoritesElement from "@/components/FavoritesElement.vue";

  const props = defineProps(['category', 'items']);
  let favoritesPerCategory = ['test'];

</script>

<template>
  <div class="card">
    <h2>{{ props.category }}</h2>
    <FavoritesElement
        v-for="item in props.items"
        :key="item.localeId"
        :item="item">
    </FavoritesElement>
  </div>
</template>

<style scoped>
  h2{
    font-size: 1.7rem;
    font-weight: bold;
  }

</style>