<script setup>
  import FavoritesElement from "@/components/FavoritesElement.vue";
  import PinElement from "@/components/PinElement.vue";
  import AddPinButton from "@/components/AddPinButton.vue";

  const props = defineProps(['category', 'items']);
  let favoritesPerCategory = ['test'];

</script>

<template>
  <div class="card">
    <h2>{{ props.category }}</h2>
    <AddPinButton v-if="category === 'Eigene Pins'" />
    <FavoritesElement
        v-if="category !== 'Eigene Pins'"
        v-for="item in props.items"
        :key="item.localeId"
        :item="item">
    </FavoritesElement>
    <PinElement
        v-if="category === 'Eigene Pins'"
        v-for="item in props.items"
        :key="item.pinId"
        :item="item">
    </PinElement>
  </div>
</template>

<style scoped>
  h2{
    font-size: 1.7rem;
    font-weight: bold;
  }

</style>