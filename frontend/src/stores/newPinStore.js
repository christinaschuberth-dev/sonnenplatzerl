import { defineStore } from 'pinia'
import axios from "axios";

export const useNewPinStore = defineStore('newPin', {
    state: () => ({
        name: '',
        category: '',
        coordinates: null
    }),
    actions: {
        async savePin() {   //TODO: ANPASSEN AN BACKEND
            const [lat, lng] = this.coordinates.split(', ');
            await axios.post('http://localhost:8080/api/pins', {
                name: this.name,
                category: this.category,
                latitude: lat,
                longitude: lng
            });
        }
    }
})