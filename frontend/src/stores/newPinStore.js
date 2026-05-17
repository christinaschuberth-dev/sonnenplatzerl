import { defineStore } from 'pinia'

export const useNewPinStore = defineStore('newPin', {
    state: () => ({
        name: '',
        category: '',
        coordinates: null
    })
})