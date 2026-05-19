import { defineStore } from 'pinia'
import axios from "axios";

const SERVER = '/api/user';

export const useFavoritesStore = defineStore('favorites', {
    state: () => ({
        isFavorite: false,
        favorites: []
    }),
    actions: {
        async checkIfFavorite(localeId) {
            try {
                const response = await axios.get(`${SERVER}/favorites/${localeId}`);
                this.isFavorite = response.data;
            } catch (err) {
                console.warn('Fehler beim Prüfen des Favoriten-Status:', err)
            }
        },
        async getFavorites() {
            try {
                const response = await axios.get(`${SERVER}/favorites`);
                this.favorites = response.data;
            } catch (err) {
                console.warn('Fehler beim Laden der Favoriten:', err)
            }
        },
        async addFavorite(localeId) {
            try {
                await axios.post(`${SERVER}/favorites/${localeId}`);
                this.isFavorite = true;
            } catch (err) {
                console.warn('Fehler beim Hinzufügen des Favoriten:', err)
            }
        },
        async removeFavorite(localeId) {
            try {
                await axios.delete(`${SERVER}/favorites/${localeId}`);
                this.isFavorite = false;
            } catch (err) {
                console.warn('Fehler beim Entfernen des Favoriten:', err)
            }
        }
    }
});