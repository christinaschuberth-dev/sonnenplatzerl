import { defineStore } from 'pinia'
import axios from 'axios'

export const useAdminStore = defineStore('admin', {
    state: () => ({
        pendingOutlines: []
    }),
    actions: {
        async getPendingOutlines() {
            try {
                const response = await axios.get('/api/admin/pendingOutlines')
                this.pendingOutlines = response.data;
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
        }
    }
})