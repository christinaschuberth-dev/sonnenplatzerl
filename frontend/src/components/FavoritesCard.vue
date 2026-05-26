<script setup>
import FavoritesElement from "@/components/FavoritesElement.vue";
import PinElement from "@/components/PinElement.vue";

const props = defineProps(['category', 'items']);
</script>

<template>
  <div class="favorites-section">
    <div v-if="props.items.length === 0" class="empty-state">
      <p>{{ category === 'Eigene Pins' ? 'Noch keine eigenen Pins vorhanden.' : 'Noch keine Favoriten gespeichert.' }}</p>
    </div>

    <div class="items-grid">
      <PinElement
          v-if="category === 'Eigene Pins'"
          v-for="item in props.items"
          :key="item.pinId"
          :item="item"
      />
      <FavoritesElement
          v-if="category !== 'Eigene Pins'"
          v-for="item in props.items"
          :key="item.localeId"
          :item="item"
      />
    </div>
  </div>
</template>

<style scoped>
.favorites-section {
  padding: 1rem 1rem;
  background-color: rgba(128, 128, 128, 0.14);
  border-radius: 1rem;
}

.empty-state p {
  color: rgba(136, 136, 136, 0.12);
  font-size: 0.9rem;
  padding: 1rem 0;
}

.items-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
  justify-items: center;

}

@media (min-width: 768px) {
  .items-grid {
    grid-template-columns: repeat(3, 1fr);
    justify-items: stretch;
  }
}
</style>