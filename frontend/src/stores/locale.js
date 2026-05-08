import { defineStore } from 'pinia'
import axios from 'axios'
const SERVER = '/api/locale';

export const useLocaleStore = defineStore('locales', {
  state: () => ({
    locales: [],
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
      console.log(boundingBoxCoor, "hzhz")
      try {
        this.error = null;
        const response = await axios.get(SERVER+'?swLngStr='+boundingBoxCoor.sw.lng+'&swLatStr='+boundingBoxCoor.sw.lat+'&neLngStr='+boundingBoxCoor.ne.lng+'&neLatStr='+boundingBoxCoor.ne.lat);
        console.log(response.data)
        this.locales = response.data;
      } catch (err) {
        this.handleError(err);
      }
    }
  }
})