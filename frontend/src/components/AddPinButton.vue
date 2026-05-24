<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

function goToAddPin() {
  router.push('/updateFavorites')
}
</script>

<template>
  <button class="add-pin-btn" @click="goToAddPin">+</button>
</template>

<style scoped>
  .add-pin-btn {
    position: absolute;
    top: 0.8rem;
    right: 0.8rem;
    width: 35px;
    height: 35px;
    border-radius: 50%;
    border: none;
    background-color: #FF6D00;
    color: white;
    font-size: 2.5rem;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
  }
</style>