<script setup>

  import { useRouter } from 'vue-router';

  const router = useRouter();

  function goToMap() {
    router.push('/map');
  }

</script>

<template>
  <button class="go-map-btn">
    <img
        src="@/assets/BackArrow.svg"
        @click="goToMap"
        alt="Pfeil-Symbol zum Navigieren auf die Karte"
    >
  </button>

</template>

<style scoped>
.go-map-btn {
  top: 0.8rem;
  left: 0.8rem;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  border: none;
  background-color: #515151;
  font-size: 2.5rem;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.go-map-btn:hover {
  color: #FF6D00;
}
</style>