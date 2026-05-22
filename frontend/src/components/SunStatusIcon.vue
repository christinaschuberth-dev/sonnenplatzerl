<script setup>
import barCircle from "@/assets/icons/barCircleSun.png";
import barCircleDark from "@/assets/icons/barCircleDark.png";
import barCircleDisabled from "@/assets/icons/barCircleDisabled.png";
import pubCircle from "@/assets/icons/pubCircleSun.png";
import pubCircleDark from "@/assets/icons/pubCircleDark.png";
import pubCircleDisabled from "@/assets/icons/pubCircleDisabled.png";
import cafeCircle from "@/assets/icons/cafeCircleSun.png";
import cafeCircleDark from "@/assets/icons/cafeCircleDark.png";
import cafeCircleDisabled from "@/assets/icons/cafeCircleDisabled.png";
import restaurantCircle from "@/assets/icons/restaurantCircleSun.png";
import restaurantCircleDark from "@/assets/icons/restaurantCircleDark.png";
import restaurantCircleDisabled from "@/assets/icons/restaurantCircleDisabled.png";
import starCircle from "@/assets/icons/starCircleSun.png";
import starCircleDark from "@/assets/icons/starCircleDark.png";
import starCircleDisabled from "@/assets/icons/starCircleDisabled.png";
import { computed } from "vue";

const props = defineProps({
  category: String,   // 'bar' | 'pub' | 'cafe' | 'restaurant' | 'star' | ...
  inSun: {            // true = sun, false = shade, null/undefined = no outdoor
    type: Boolean,
    default: null
  },
  hasOutdoor: {
    type: Boolean,
    default: false
  }
});


const pinMap = {
  bar:        { sun: barCircle,        dark: barCircleDark,        disabled: barCircleDisabled },
  pub:        { sun: pubCircle,        dark: pubCircleDark,        disabled: pubCircleDisabled },
  cafe:       { sun: cafeCircle,       dark: cafeCircleDark,       disabled: cafeCircleDisabled },
  restaurant: { sun: restaurantCircle, dark: restaurantCircleDark, disabled: restaurantCircleDisabled },
  star:       { sun: starCircle,       dark: starCircleDark,       disabled: starCircleDisabled },
};


const icon = computed(() => {
  const pins = pinMap[props.category?.toLowerCase()];
  if (!pins) return basicPin;
  if (!props.hasOutdoor) return pins.disabled;
  return props.inSun ? pins.sun : pins.dark;
});

const altText = computed(() => {
  if (!props.hasOutdoor) return 'Kein Außenbereich';
  return props.inSun ? 'Sonnig' : 'Im Schatten';
});
</script>

<template>
  <img class="sun-status-icon" :src="icon" :alt="altText" />
</template>

<style scoped>

.sun-status-icon {
  width: 25px;
  height: auto;
}

</style>