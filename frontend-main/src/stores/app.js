// Utilities
import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {

  state: () => ({
    darkMode: localStorage.getItem('darkMode') === 'true' || false,

    sidebar: {
      isRail: true,
      isExpanded: false
    },

    adminDialogOpen: false,
    adminDialogPosition: { x: 100, y: 100 }
  }),

  actions: {

    setDarkMode(value) {
      this.darkMode = value;
      localStorage.setItem('darkMode', value);
    },

    setSidebarRail(value) {
      this.sidebar.isRail = value
    },

    setSidebarExpanded(value) {
      this.sidebar.isExpanded = value
    },

    toggleSidebarRail() {
      this.sidebar.isRail = !this.sidebar.isRail
    },

    setAdminDialogOpen(value) {
      this.adminDialogOpen = value;
    },
    setAdminDialogPosition(position) {
      this.adminDialogPosition = position;
    }
  },

  getters: {
    
    shouldShowSidebarContent() {
      return !this.sidebar.isRail || this.sidebar.isExpanded
    }
  }
})
