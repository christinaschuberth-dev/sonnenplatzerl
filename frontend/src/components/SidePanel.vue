<script setup>
import LocaleDetails from "@/components/LocaleDetails.vue";
import LocalList from "@/components/LocalList.vue";
import { useRoute } from 'vue-router';
import { computed } from 'vue';

const emit = defineEmits(['localeSelected', 'setInput', 'refreshMap', 'zoomTo']);

const props = defineProps({
  showDetails: Boolean,
  showList: Boolean,
  inSunMap: Object
});

const route = useRoute();
const isPickerOutdoor  = computed(() => route.query.mode === 'outdoor');
</script>

<template>
  <!-- Desktop -->

    <div class="desktop-panel" v-if="(showDetails || showList)">
      <LocaleDetails v-if="showDetails"
                     :inSunMap="props.inSunMap"
                     @zoomTo="emit('zoomTo', $event)"
                     @refreshMap="emit('refreshMap')"/>
      <LocalList v-else-if="showList" :inSunMap="props.inSunMap"
                 @localeSelected="emit('localeSelected', $event)"
                 @setInput="emit('setInput', $event)"/>
    </div>


  <!-- Mobile -->
  <div class="mobile-panel"  :class="{ 'panel-open': (showDetails || showList) && !isPickerOutdoor  }">
    <div class="drag-handle"></div>
    <LocaleDetails v-if="showDetails"
                   :inSunMap="props.inSunMap"
                   @zoomTo="emit('zoomTo', $event)"
                   @refreshMap="emit('refreshMap')"/>
    <LocalList v-else-if="showList" :inSunMap="props.inSunMap"
               @localeSelected="emit('localeSelected', $event)"
               @setInput="emit('setInput', $event)"/>
  </div>
</template>

<style scoped>
   /* Desktop: unter Searchbar, gleiche Breite */
 .desktop-panel {
   position: absolute;
   top: 70px;
   left: 2rem;
   width: 25rem;
   max-width: 500px;
   max-height: calc(100vh - 100px);
   overflow-y: auto;
   z-index: 9;
   background: white;
   border-radius: 0 0 20px 20px;
   box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
 }

/* Mobile: Bottom Sheet */
.mobile-panel {
  position: absolute;
  bottom: 0px;
  left: 0px;
  right: 0px;
  z-index: 10;
  background: white;
  border-radius: 16px 16px 0 0;
  max-height: 50vh;
  overflow-y: auto;
  transform: translateY(100%);
  transition: transform 0.3s ease;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.15);
}

.mobile-panel.panel-open {
  transform: translateY(0);
}

.drag-handle {
  width: 40px;
  height: 4px;
  background: #ddd;
  border-radius: 2px;
  margin: 10px auto 5px;
}

/* Desktop: SidePanel zeigen, Mobile: verstecken */
@media (min-width: 768px) {
  .mobile-panel {
    display: none;
  }
}

/* Mobile: Desktop Panel verstecken */
@media (max-width: 767px) {
  .desktop-panel {
    display: none;
  }


}

</style>