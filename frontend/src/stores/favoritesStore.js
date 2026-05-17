import { defineStore } from 'pinia'
import axios from "axios";

export const useFavoritesStore = defineStore('favorites', {
    state: () => ({
        isFavorite: false
    }),
    actions: {
        async checkIfFavorite(localeId) {
            const response = await axios.get(`http://localhost:8080/api/favorites/${localeId}`);
            this.isFavorite = response.data;
        }
    }
});