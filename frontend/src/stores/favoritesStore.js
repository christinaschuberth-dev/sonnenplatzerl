import { defineStore } from 'pinia'
import axios from "axios";

const SERVER = '/api/user';

export const useFavoritesStore = defineStore('favorites', {
    state: () => ({
        isFavorite: {},
        favorites: []
    }),
    actions: {
        isFavorite(localeId) {
          return this.isFavorite[localeId] ?? false; //?? returns false if null or undefined
        },
        async checkIfFavorite(localeId) {
            try {
                const response = await axios.get(`${SERVER}/favorites/${localeId}`);
              this.isFavorite[localeId] = response.data;
            } catch (err) {
                console.warn('Fehler beim Prüfen des Favoriten-Status:', err)
            }
        },
        async getFavorites() {
            try {
                const response = await axios.get(`${SERVER}/favorites`);
                this.favorites = response.data;
                this.favorites.forEach(f => {
                  this.isFavorite[f.localeId] = true;
                })
            } catch (err) {
                console.warn('Fehler beim Laden der Favoriten:', err)
            }
        },
        async addFavorite(localeId) {
            try {
                await axios.post(`${SERVER}/favorites/${localeId}`);
                this.isFavorite[localeId] = true;
            } catch (err) {
                console.warn('Fehler beim Hinzufügen des Favoriten:', err)
            }
        },
        async removeFavorite(localeId) {
            try {
                await axios.delete(`${SERVER}/favorites/${localeId}`);
                this.isFavorite[localeId] = false;
            } catch (err) {
                console.warn('Fehler beim Entfernen des Favoriten:', err)
            }
        }
    }
});