import { defineStore } from 'pinia'
import axios from 'axios'
const SERVER = '/api/auth';

export const useUserStore = defineStore('user', {
  state: () => ({
    jwt: null,
    error: null
  }),
  actions: {
    handleError(err){
      if (err.response) {
        this.error = err.response.data?.message || `Serverfehler: ${err.response.status}`;
      } else if (err.request) {
        // Anfrage wurde gesendet, aber keine Antwort erhalten
        this.error = 'Server nicht erreichbar';
      } else {
        this.error = err.message;
      }
    },
    async createUser(user){
      try {
        this.error = null;
        const response = await axios.post(SERVER + "/register", user);
      } catch (err) {
        this.handleError(err);
      }
    },
    async loginUser(user){
      try {
        this.error = null;
        const response = await axios.post(SERVER + "/login", user);
        this.jwt = response.data.jwt;
        localStorage.setItem("jwt", response.data.jwt);
      } catch (err) {
        this.handleError(err);
      }
    },
    logout(){
        localStorage.removeItem("jwt");
        this.jwt = null;
    }
  }
})