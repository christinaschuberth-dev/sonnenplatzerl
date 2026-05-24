import { defineStore } from 'pinia'
import axios from "axios";

export const useNewPinStore = defineStore('newPin', {
    state: () => ({
        name: '',
        category: '',
        coordinates: '',
        pinId: null
    }),
    actions: {
        async savePin() {
            const [lat, lng] = this.coordinates.split(', ');

            const categoryMap = {
                'Restaurant': 'restaurant',
                'Bar': 'bar',
                'Pub': 'pub',
                'Café': 'cafe',
                'Gebäude': 'public_building'
            }

            const data = {
                pinName: this.name,
                categoryName: categoryMap[this.category] ?? this.category,
                lat: parseFloat(lat),
                lng: parseFloat(lng)
            }

            if (this.pinId) {
                await axios.put(`/api/user/personalPin/${this.pinId}`, data);
            } else {
                await axios.post('/api/user/personalPin', data);
            }

            this.pinId = null;
        }
    }
})