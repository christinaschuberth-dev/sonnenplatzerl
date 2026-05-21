import { defineStore } from 'pinia'
import axios from 'axios'
const SERVER = '/api/locale';
const SERVER_OUTLINE = '/api/locale/outlines';
export const useLocaleStore = defineStore('locales', {
  state: () => ({
    locales: [],
    outlines: [],
    selectedLocale: null,
    currentBounds: null,
    searchTerm: '',
    error: null
  }),

  actions: {
    handleError(err) {
      if (err.response) {
        this.error = err.response.data?.message || `Serverfehler: ${err.response.status}`;
      } else if (err.request) {
        // Anfrage wurde gesendet, aber keine Antwort erhalten
        this.error = 'Server nicht erreichbar';
      } else {
        this.error = err.message;
      }
    },
    async getLocaleList(boundingBoxCoor) {
      //console.log(boundingBoxCoor)
      try {
        this.error = null;
        const response = await axios.get(SERVER+'?swLngStr='+boundingBoxCoor.sw.lng+'&swLatStr='+boundingBoxCoor.sw.lat+'&neLngStr='+boundingBoxCoor.ne.lng+'&neLatStr='+boundingBoxCoor.ne.lat);
        console.log(response.data)
        this.locales = response.data;
      } catch (err) {
        this.handleError(err);
      }
    },
    async getLocaleListFromCategory(boundingBoxCoor, category){
      console.log('huhu');
      console.log(boundingBoxCoor);
      try {
        this.error = null;
        const response = await axios.get(`${SERVER}/category?swLngStr=${boundingBoxCoor.sw.lng}&swLatStr=${boundingBoxCoor.sw.lat}&neLngStr=${boundingBoxCoor.ne.lng}&neLatStr=${boundingBoxCoor.ne.lat}&category=${category}`);
        console.log(response.data)
        this.locales = response.data;
      } catch (err) {
        this.handleError(err);
      }
    },
    async searchByName(name){
      try {
        this.error = null;
        const response = await axios.get(`${SERVER}/search?name=${name}`);
        console.log(response.data)
        this.locales = response.data;
      } catch (err) {
        this.handleError(err);
      }
    },
    async getLocaleOutlineList(ids) {
      //console.log(ids)
      try {
        this.error = null;
        const response = await axios.get(SERVER_OUTLINE, { params: { idList: ids } });
        //console.log(response.data)
        this.outlines = response.data;
      } catch (err) {
        this.handleError(err);
      }
    },
    setSelectedLocale(locale) {
      this.selectedLocale = locale;
    },
    setSearchTerm(term){
      this.searchTerm = term;
    }
  }
})