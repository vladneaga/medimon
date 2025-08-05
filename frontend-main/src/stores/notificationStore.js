import { defineStore } from 'pinia'

export const useNotificationStore = defineStore('notification', {
    state: () => ({
        snackbar: false,
        snackbarText: '',
        snackbarColor: 'success',
    }),
    actions: {
        showSnackbar(text, color = 'success') {
            this.snackbarText = text
            this.snackbarColor = color
            this.snackbar = true
        },
        hideSnackbar() {
            this.snackbar = false
            this.snackbarText = ''
            this.snackbarColor = 'success'
        }
    }
})