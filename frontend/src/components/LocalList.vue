<script setup>
import { useLocaleStore } from "@/stores/locale.js";
import pubCircleSun from "@/assets/icons/pubCircleSun.png";
import pubCircleDark from "@/assets/icons/pubCircleDark.png";
import pubCircleDisabled from "@/assets/icons/pubCircleDisabled.png";
import cafeCircleSun from "@/assets/icons/cafeCircleSun.png";
import cafeCircleDark from "@/assets/icons/cafeCircleDark.png";
import cafeCircleDisabled from "@/assets/icons/cafeCircleDisabled.png";
import restaurantCircleSun from "@/assets/icons/restaurantCircleSun.png";
import restaurantCircleDark from "@/assets/icons/restaurantCircleDark.png";
import restaurantCircleDisabled from "@/assets/icons/restaurantCircleDisabled.png";
import barCircleSun from "@/assets/icons/barCircleSun.png";
import barCircleDark from "@/assets/icons/barCircleDark.png";
import barCircleDisabled from "@/assets/icons/barCircleDisabled.png";

const localeStore = useLocaleStore();

const emit = defineEmits(['localeSelected', 'setInput']);

const props = defineProps({
  inSunMap: {
    type: Object,
    required: true
  }
});

const selectLocale = (locale) => {
  localeStore.setSelectedLocale(locale);
  emit('localeSelected', locale);
  emit('setInput', locale.name);
}

const icons = {
  pub:{
    sun: pubCircleSun,
    dark: pubCircleDark,
    disabled: pubCircleDisabled
  },
  cafe:{
    sun: cafeCircleSun,
    dark: cafeCircleDark,
    disabled: cafeCircleDisabled
  },
  restaurant:{
    sun: restaurantCircleSun,
    dark: restaurantCircleDark,
    disabled: restaurantCircleDisabled
  },
  bar:{
    sun: barCircleSun,
    dark: barCircleDark,
    disabled: barCircleDisabled
  },
};

const getIcon = (locale) => {
  if (!locale?.category?.name) return null;

  const categoryIcons = icons[locale.category.name];
  if (!categoryIcons) return null;

  const isInSun = props.inSunMap?.[locale.localeId];
  if (!locale.outdoorSeating) return categoryIcons.disabled;
  return isInSun ? categoryIcons.sun : categoryIcons.dark;
};
</script>

<template>
  <div class="searchHistoryContainer">
    <div v-for="locale in localeStore.locales"
         :key="locale.localeId"
         class="d-flex mb-2 localeSearch align-items-center"
         @click="selectLocale(locale)">
      <img
          v-if="getIcon(locale)"
          :src="getIcon(locale)"
          class="locale-icon"
      />
      <div class="ms-3">
        <div>{{ locale.name }}</div>
        <div class="d-flex">
          <div><span>{{locale.streetname}},</span></div>
          <div class="ms-1"> <span>{{ locale.city }}</span></div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
.h{
  height: 20px;
}
.searchHistoryContainer{

  border-bottom-left-radius: 20px;
  border-bottom-right-radius: 20px;
  padding-bottom: 5px;
  background-color: #ffffff;
  max-height: 300px;
  overflow: auto;
}

.localeSearch{
  padding: 10px 20px;
  background-color: #ffffff;
  &:hover{
    background-color: #f5f5f5;
    cursor: pointer;
  }

}

.locale-icon{
  height: 25px;
}
</style>