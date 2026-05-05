import { defineStore } from 'pinia'

export const useNotificationStore = defineStore('notification', {
    state: () => ({
        message: '',
        type: '' // 'success', 'error', 'info'
    }),

    actions: {
        showMessage(msg, type = 'info') {
            this.message = msg
            this.type = type

            setTimeout(() => {
                this.clearMessage()
            }, 3000)
        },

        clearMessage() {
            this.message = ''
            this.type = ''
        }
    }
})