import { defineStore } from 'pinia'
import axios from "axios";

const SERVER = '/api/user';

export const useFavoritesStore = defineStore('favorites', {
    state: () => ({
        favoriteStatus: {},
        favorites: [],
        pins: []
    }),
    actions: {
        isFavorite(localeId) {
          return this.favoriteStatus[localeId] ?? false; //?? returns false if null or undefined
        },
        async checkIfFavorite(localeId) {
            try {
                const response = await axios.get(`${SERVER}/favorites/${localeId}`);
              this.favoriteStatus[localeId] = response.data;
            } catch (err) {
                console.warn('Fehler beim Prüfen des Favoriten-Status:', err)
            }
        },
        async getFavorites() {
            try {
                const response = await axios.get(`${SERVER}/favorites`);
                this.favorites = response.data;
                this.favorites.forEach(f => {
                  this.favoriteStatus[f.localeId] = true;
                })
            } catch (err) {
                console.warn('Fehler beim Laden der Favoriten:', err)
            }
        },
        async addFavorite(localeId) {
            try {
                await axios.post(`${SERVER}/favorites/${localeId}`);
                this.favoriteStatus[localeId] = true;
            } catch (err) {
                console.warn('Fehler beim Hinzufügen des Favoriten:', err)
            }
        },
        async removeFavorite(localeId) {
            try {
                await axios.delete(`${SERVER}/favorites/${localeId}`);
                this.favoriteStatus[localeId] = false;
            } catch (err) {
                console.warn('Fehler beim Entfernen des Favoriten:', err)
            }
        },
        async getPins() {
            try {
                const response = await axios.get('/api/user/personalPin');
                this.pins = response.data;
            } catch (err) {
                console.warn('Fehler beim Laden der Pins:', err)
            }
        },
        async deletePin(pinId) {
            try {
                await axios.delete(`/api/user/personalPin/${pinId}`);
                this.pins = this.pins.filter(p => p.pinId !== pinId);
            } catch (err) {
                console.warn('Fehler beim Löschen des Pins:', err)
            }
        }
    }
});