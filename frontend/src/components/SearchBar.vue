<script setup>
import {useLocaleStore} from "@/stores/locale.js";
import MapFilter from "@/components/MapFilter.vue";
import LocalList from "@/components/LocalList.vue";
import { ref, watch, computed } from 'vue';

const localeStore = useLocaleStore();
const props = defineProps(['boundingBox', 'inSunMap', 'showDetails', 'showList', 'inputValue']);
const emit = defineEmits(['localesUpdated', 'inputValue','updateShowList', 'reloadLocales', 'closeDetails']);
const showHistory = ref(false);
const showList = ref(false);
let searchTimeout = null;


const input = computed({
  get: () => localeStore.searchTerm,
  set: (value) => { localeStore.searchTerm = value }
});

watch(() => props.showList, (value) => {
  showList.value = value;
});

watch(() => props.inputValue, (value) => {
  input.value = value ?? '';
  console.log(input.value);
})

const searchName = async () => {
  if (input.value.length === 0) {
    showList.value = false;
    localeStore.locales = [];
    emit('inputValue', '');
    emit('updateShowList', false);
    return;
  } else {
    showList.value = true;
    emit('updateShowList', true);
  }


  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(async () => {
    await localeStore.searchByName(input.value);
  }, 300);


}
const clearInput = () => {
  input.value = '';
  showList.value = false;
  localeStore.locales = [];
  emit('inputValue', '');
  emit('updateShowList', false);
  emit('reloadLocales');
  emit('closeDetails');
  console.log('ende clear input')
}

const categoryInput = (filter) => {
  input.value = filter;
  emit('inputValue', filter);
  emit('updateShowList', true);
  emit('closeDetails');
}

const confirmSearch = () => {
  emit('inputValue', input.value);
  emit('localesUpdated');
}


</script>

<template>
  <div class="d-flex flex-column w-100">
    <!-- Searchbar + Filter nebeneinander (Desktop) / Searchbar allein (Mobile) -->
    <div class="d-flex align-items-start w-100">
      <div class="d-flex flex-column flex-grow">
        <div class="search-container d-flex justify-content-between align-items-center px-3"
             :class="{ 'search-open': showList || props.showDetails }">
          <input class="form-control search-input" type="text"
                 placeholder="Suche..." aria-label="Search"
                 v-model='input'
                 @input='searchName'
                 @keydown.enter="confirmSearch"
                 @focus="showHistory = true"
                 @blur="showHistory = false">
          <div class="d-flex">
            <button @click="confirmSearch" class="btn btn-transparent">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-search" viewBox="0 0 16 16">
                <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001q.044.06.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1 1 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0"/>
              </svg>
            </button>
            <button @click="clearInput" class="btn btn-transparent">
              <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-x-lg" viewBox="0 0 16 16">
                <path d="M2.146 2.854a.5.5 0 1 1 .708-.708L8 7.293l5.146-5.147a.5.5 0 0 1 .708.708L8.707 8l5.147 5.146a.5.5 0 0 1-.708.708L8 8.707l-5.146 5.147a.5.5 0 0 1-.708-.708L7.293 8z"/>
              </svg>
            </button>
          </div>
        </div>

        <!-- Filter unter Searchbar nur auf Mobile -->
        <div class="filter-row-mobile">
          <MapFilter :boundingBox="props.boundingBox" @localesUpdated="emit('localesUpdated')" @category="categoryInput"/>
        </div>
      </div>

      <!-- Filter rechts neben Searchbar nur auf Desktop -->
      <div class="filter-row-desktop ms-2">
        <MapFilter :boundingBox="props.boundingBox" @localesUpdated="emit('localesUpdated')" @category="categoryInput"/>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-row-mobile {
  display: none;
  overflow-x: auto;
  overflow-y: hidden;
  white-space: nowrap;
  padding: 6px 0;
  scrollbar-width: none;
  -ms-overflow-style: none;
  width: 100%;
  max-width: 100vw;
}


.filter-row-mobile::-webkit-scrollbar {
  display: none;
}

/* Desktop: Filter rechts neben Searchbar */
.filter-row-desktop {
  display: block;
}





  .search-container {
    background-color: white;
    border-radius: 35px;
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
    padding: 10px;
    max-width: 500px;
    width: 25rem;
    transition: all 0.3s ease;

  }

  .search-open{
    border-top-left-radius: 20px;
    border-top-right-radius: 20px;
    border-bottom-right-radius: 0px;
    border-bottom-left-radius: 0px;
    border-bottom: 1px solid rgba(128, 128, 128, 0.27);
  }

  .search-container:hover {
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.15);
  }

  .form-control.search-input {
    border: none;
    background: transparent;
    padding-left: 10px;
    font-size: 1rem;
    height: 35px;
    width: 80%;
  }

  .form-control.search-input:focus {
    box-shadow: none;
    outline: none;
  }

@media (max-width: 767px) {
  .filter-row-mobile {
    display: block; /* auf Mobile anzeigen */
  }

  .filter-row-desktop {
    display: none; /* auf Mobile verstecken */
  }

  .search-container {
    width: 19rem;

  }

  .search-open{
    border-radius: 50px;
  }
}


</style>