<script setup>

  import router from "@/router/index.js";
  import {ref} from "vue";
  import {useNewPinStore} from "@/stores/newPinStore.js";

  const newPinStore = useNewPinStore();
  const pinName = ref(newPinStore.name ?? '');
  const pinCategory = ref(newPinStore.category ?? '');
  const pinCoordinates = ref(newPinStore.coordinates ?? '');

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
      const { latitude, longitude } = position.coords;
      pinCoordinates.value = `${latitude.toFixed(5)}, ${longitude.toFixed(5)}`;
      newPinStore.coordinates = pinCoordinates.value;
    });
  }

  async function submitForm() {
    newPinStore.name = pinName.value;
    newPinStore.category = pinCategory.value;
    await newPinStore.savePin();
    newPinStore.name = '';
    newPinStore.category = '';
    newPinStore.coordinates = null;
    router.push('/favorites');
  }
</script>

<template>
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-4">

    <form class="column g-3 w-100 my-4 card form-card"  @submit.prevent="submitForm">

      <!--Pin Name-->
      <div class="mb-3">
        <div class="form-floating">
          <input
              type="text"
              class="form-control"
              id="pinName"
              placeholder="Mein Pin"
              v-model="pinName"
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
      </div>


      <!--Pin Category-->
      <div class="form-group">
        <label for="pinCategory">Pin Kategorie</label>
        <select multiple class="form-control" id="pinCategory">
          <option>-keine auswählen-</option>
          <option>2</option>
          <option>3</option>
          <option>4</option>
          <option>5</option>
        </select>

        <!--
        <small style="color: red" v-for="error in passwordErrors" :key="error.$uid">
          {{ error }}
        </small>
        -->
      </div>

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