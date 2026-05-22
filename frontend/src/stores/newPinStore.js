import { defineStore } from 'pinia'
import axios from "axios";

export const useNewPinStore = defineStore('newPin', {
    state: () => ({
        name: '',
        category: '',
        coordinates: null
    }),
    actions: {
        async savePin() {
            const [lat, lng] = this.coordinates.split(', ');
            await axios.post('/api/user/personalPin', {
                pinName: this.name,
                categoryName: this.category,
                lat: parseFloat(lat),
                lng: parseFloat(lng)
            });
        }
    }
})