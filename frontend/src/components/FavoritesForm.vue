<script setup>

  import router from "@/router/index.js";
  import {ref} from "vue";
  import {useNewPinStore} from "@/stores/newPinStore.js";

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
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-4">

    <form class="column g-3 w-100 my-4 card form-card"  @submit.prevent="submitForm">

      <!--Pin Name-->

      <div class="form-floating mb-3">
        <input
            type="text"
            class="form-control"
            id="pinName"
            placeholder="Mein Pin"
            v-model="pinName"
            required
        >
        <!--
        v-model="state.username"
        :class="showError(r$.username)"
        @blur="r$.username.$touch()"
        -->
        <label for="pinName">Pin Name</label>
      </div>
        <!--
        <small style="color: red" v-for="error in usernameErrors" :key="error.$uid">
          {{ error }}
        </small>
        -->



      <!--Pin Category-->
      <div class="form-floating mb-3">
        <select class="form-select" id="pinCategory" v-model="pinCategory">
          <option value="">- keine auswählen -</option>
          <option value="Restaurant">Restaurant</option>
          <option value="Bar">Bar</option>
          <option value="Pub">Pub</option>
          <option value="Café">Café</option>
          <option value="Gebäude">Gebäude</option>
        </select>
        <label for="pinCategory">Pin Kategorie</label>
      </div>

        <!--
        <small style="color: red" v-for="error in passwordErrors" :key="error.$uid">
          {{ error }}
        </small>
        -->


      <!--Pin-Koordinaten-->
      <div class="mb-3 coordinates-box">
        <button type="button" @click="goToMapPicker" class="btn btn-primary mb-3">Ort auf Karte wählen</button>
        <button type="button" @click="useCurrentLocation" class="btn btn-primary mb-3">Aktueller Standort</button>
        <input
            type="text"
            class="form-control"
            id="pinCoordinates"
            :value="pinCoordinates"
            disabled placeholder="Standort wählen"
            required
        />
      </div>

      <!--Submit-->
      <button type="submit" class="submit-btn btn btn-primary mb-3 w-100" :disabled="!pinCoordinates || !pinName">Speichern</button>

    </form>
  </div>
</template>

<style scoped>
  .coordinates-box {
    margin: 0 1rem 0 1rem;
  }

  .coordinates-box button {
    width: 100%;
  }
</style>