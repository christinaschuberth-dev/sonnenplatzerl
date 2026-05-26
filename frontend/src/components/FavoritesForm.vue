<script setup>

  import router from "@/router/index.js";
  import {ref} from "vue";
  import {useNewPinStore} from "@/stores/newPinStore.js";
  import GoBackArrow from "@/components/GoBackArrow.vue";

  const newPinStore = useNewPinStore();
  const pinName = ref(newPinStore.name ?? '');
  const pinCoordinates = ref(newPinStore.coordinates ?? '');
  const reverseCategoryMap = {
    'restaurant': 'Restaurant',
    'bar': 'Bar',
    'pub': 'Pub',
    'cafe': 'Café',
    'public_building': 'Gebäude'
  }
  const pinCategory = ref(reverseCategoryMap[newPinStore.category] ?? newPinStore.category ?? '');

  function goToMapPicker() {
    pinCoordinates.value = '';
    newPinStore.coordinates = null;

    newPinStore.name = pinName.value;
    newPinStore.category = pinCategory.value;
    router.push({ path: '/map', query: { picker: true } })
  }

  function useCurrentLocation() {
    pinCoordinates.value = '';
    newPinStore.coordinates = null;

    navigator.geolocation.getCurrentPosition((position) => {
      const latitude = position.coords.latitude;
      const longitude = position.coords.longitude;
      pinCoordinates.value = `${latitude.toFixed(5)}, ${longitude.toFixed(5)}`;
      newPinStore.coordinates = pinCoordinates.value;
    });
  }

  async function submitForm() {
    console.log('pinId:', newPinStore.pinId)
    console.log('category:', pinCategory.value)
    //pinCategoryName setzen:
    const categoryMap = {
      'Restaurant': 'restaurant',
      'Bar': 'bar',
      'Pub': 'pub',
      'Café': 'cafe',
      'Gebäude': 'public_building'
    }

    try {
      newPinStore.name = pinName.value;
      newPinStore.category = categoryMap[pinCategory.value];
      newPinStore.coordinates = pinCoordinates.value;
      await newPinStore.savePin();
      newPinStore.name = '';
      newPinStore.category = '';
      newPinStore.coordinates = '';
      newPinStore.pinId = null;
      router.push('/favorites');
    } catch (err) {
      console.error('Fehler beim Speichern:', err)
    }
  }
</script>

<template>
  <div class="page">

    <form class="form-card"  @submit.prevent="submitForm">
      <GoBackArrow></GoBackArrow>


      <!--Pin Name-->

      <div class="field">
        <label for="pinName">Pin Name</label>
        <input
            type="text"
            id="pinName"
            placeholder="Mein Pin"
            v-model="pinName"
            required
        >
      </div>

      <!--Pin Category-->
      <div class="field">
        <label for="pinCategory">Pin Kategorie</label>
        <select id="pinCategory" v-model="pinCategory">
          <option value="">- bitte auswählen -</option>
          <option value="Restaurant">Restaurant</option>
          <option value="Bar">Bar</option>
          <option value="Pub">Pub</option>
          <option value="Café">Café</option>
          <option value="Gebäude">Gebäude</option>
        </select>

      </div>

      <div class="divider"></div>

      <!--Pin-Koordinaten-->
      <div class="field">
        <label>Standort</label>
        <div class="location-btns">
          <button type="button" @click="goToMapPicker" class="btn-outline">
            <img src="@/assets/locationIcon.svg" alt="Standort-Icon">
            Karte wählen
          </button>
          <button type="button" @click="useCurrentLocation" class="btn-outline">
            <img src="@/assets/standortIcon.svg" alt="Standort-Icon">
            Standort
          </button>
        </div>
        <input
            type="text"
            id="pinCoordinates"
            :value="pinCoordinates"
            disabled
            placeholder="Standort wählen"
            required
        />
      </div>

      <!--Submit-->
      <button type="submit" class="btn-primary" :disabled="!pinCoordinates || !pinName">Speichern</button>

    </form>
  </div>
</template>

<style scoped>
.page {
min-height: 100vh;
display: flex;
align-items: center;
justify-content: center;
padding: 1.5rem;
background-color: #f5f5f5;
}

.form-card {
background: white;
border-radius: 16px;
border: 0.5px solid #e0e0e0;
padding: 20px;
display: flex;
flex-direction: column;
gap: 14px;
width: 100%;
max-width: 420px;
}

.field {
display: flex;
flex-direction: column;
gap: 6px;
}

.field label {
font-size: 0.8rem;
color: #666;
}

.field input,
.field select {
height: 40px;
border-radius: 8px;
border: 0.5px solid #ccc;
background: #f9f9f9;
padding: 0 12px;
font-size: 0.875rem;
width: 100%;
}

.field input:disabled {
color: #aaa;
}

.divider {
height: 0.5px;
background: #e0e0e0;
}

.location-btns {
display: grid;
grid-template-columns: 1fr 1fr;
gap: 8px;
}

.btn-outline {
height: 36px;
border-radius: 8px;
border: 0.5px solid #ccc;
background: transparent;
font-size: 0.8rem;
cursor: pointer;
display: flex;
align-items: center;
justify-content: center;
gap: 6px;
}

.btn-primary {
height: 40px;
border-radius: 8px;
border: none;
background: #FF6D00;
color: white;
font-size: 1rem;
font-weight: 500;
cursor: pointer;
width: 100%;
}

.btn-primary:disabled {
opacity: 0.35;
cursor: not-allowed;
}
</style>