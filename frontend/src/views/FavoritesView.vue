<script setup>
import FavoritesCard from "@/components/FavoritesCard.vue";
import { useFavoritesStore } from "@/stores/favoritesStore.js";
import { onMounted, ref } from "vue";
import GoBackArrow from "@/components/GoBackArrow.vue";
import LogOutButton from "@/components/LogOutButton.vue";
import AddPinButton from "@/components/AddPinButton.vue";

const favoritesStore = useFavoritesStore();
const activeTab = ref('pins');

onMounted(async () => {
  await favoritesStore.getFavorites();
  await favoritesStore.getPins();
})
</script>

<template>
  <div class="favorites-page">

    <div class="top-bar">
      <GoBackArrow />
      <h1 class="page-title">Mein Profil</h1>
      <LogOutButton />
    </div>

    <div class="tab-bar">
      <button
          class="tab-btn"
          :class="{ active: activeTab === 'pins' }"
          @click="activeTab = 'pins'"
      >
        Eigene Pins
      </button>
      <button
          class="tab-btn"
          :class="{ active: activeTab === 'lokale' }"
          @click="activeTab = 'lokale'"
      >
        Lokale
      </button>
      <AddPinButton class="add-btn" />
    </div>

    <div class="tab-content">
      <div v-if="activeTab === 'pins'">
        <FavoritesCard category="Eigene Pins" :items="favoritesStore.pins" />
      </div>
      <div v-if="activeTab === 'lokale'">
        <FavoritesCard category="Lokale" :items="favoritesStore.favorites" />
      </div>
    </div>

  </div>
</template>

<style scoped>
.favorites-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1.5rem 2rem;
  border-left: 1px solid #e0e0e0;
  border-right: 1px solid #e0e0e0;
  background-color: white;
  min-height: 100vh;
}
.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.8rem 0;
  position: sticky;
  top: 0;
  background-color: white;
  z-index: 1;
}

.page-title {
  font-size: 1.5rem;
  font-weight: bold;
  margin: 0;
}

.tab-bar {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  border-bottom: 1px solid #e0e0e0;
  margin-bottom: 1.5rem;
  padding-bottom: 0;
}

.tab-btn {
  background: none;
  border: none;
  font-size: 1rem;
  font-weight: 500;
  color: #888;
  padding: 0.75rem 0;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  transition: color 0.2s, border-color 0.2s;
}

.tab-btn.active {
  color: #1a1a1a;
  border-bottom: 2px solid #FF6D00;
}

.tab-btn:hover {
  color: #1a1a1a;
}

.add-btn {
  margin-left: auto;
}
</style>