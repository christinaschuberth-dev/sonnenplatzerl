import { defineStore } from 'pinia'
import axios from 'axios'

export const usePendingOutlineStore = defineStore('pendingOutline', {
    state: () => ({
        pendingOutlines: [],
        currentIndex: 0
    }),
    getters: {
        currentOutline: (state) => state.pendingOutlines[state.currentIndex] ?? null,
        hasMore: (state) => state.pendingOutlines.length > 0
    },
    actions: {
        async getPendingOutlines() {
            try {
                const response = await axios.get('/api/admin/pendingOutlines')
                this.pendingOutlines = response.data
                this.currentIndex = 0
            } catch (err) {
                console.warn('Fehler beim Laden:', err)
            }
        },
        async approveOutline(id) {
            try {
                await axios.put(`/api/admin/pendingOutlines/${id}/approve`)
                this.pendingOutlines = this.pendingOutlines.filter(p => p.id !== id)
            } catch (err) {
                console.warn('Fehler beim Bestätigen:', err)
            }
        },
        async rejectOutline(id) {
            try {
                await axios.delete(`/api/admin/pendingOutlines/${id}`)
                this.pendingOutlines = this.pendingOutlines.filter(p => p.id !== id)
            } catch (err) {
                console.warn('Fehler beim Verwerfen:', err)
            }
        },
        setCurrentIndex(index) {
            this.currentIndex = index
        }
    }
});