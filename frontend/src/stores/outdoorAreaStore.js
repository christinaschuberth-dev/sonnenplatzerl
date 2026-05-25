import { defineStore } from 'pinia'
import axios from "axios";

const SERVER_OUTDOOR = '/api/locale/outdoor';

export const useOutdoorAreaStore = defineStore('outdoorArea', {
    state: () => ({
      coordinates: [],  // Array von { lat, lng } Objekten
      localeId: null,    // für welches Lokal
      startLat: null,
      startLng: null,
    }),
    actions: {
        addCoordinate(lat, lng) {
            this.coordinates.push({ lat, lng })
        },
        removeLastCoordinate() {
            this.coordinates.pop()
        },
        reset() {
            this.coordinates = []
            this.localeId = null
        },
        async saveOutdoorArea() {
            try {
                const coords = this.coordinates.map(c => [c.lng, c.lat])

                const geoJson = JSON.stringify({
                    type: 'Polygon',
                    coordinates: [coords]
                })

                await axios.put(`/api/locale/${this.localeId}/outline`, geoJson, {
                    headers: { 'Content-Type': 'application/json' }
                })

                this.reset()
            } catch (err) {
                console.error('Fehler beim Speichern:', err)
            }
        }
    }
})