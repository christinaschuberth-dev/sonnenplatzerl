import { defineStore } from 'pinia'

export const useOutdoorAreaStore = defineStore('outdoorArea', {
    state: () => ({
        coordinates: [],  // Array von { lat, lng } Objekten
        localeId: null    // für welches Lokal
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
        }
    }
})