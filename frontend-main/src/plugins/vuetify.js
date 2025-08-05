/**
 * plugins/vuetify.js
 *
 * Framework documentation: https://vuetifyjs.com`
 */

// Styles
import '@mdi/font/css/materialdesignicons.css'
import 'vuetify/styles'
import { useAppStore } from '@/stores/app';

// Composables
import { createVuetify } from 'vuetify'

// Theme aus localStorage lesen
const getDefaultTheme = () => {
  const storedTheme = localStorage.getItem('darkMode')
  return storedTheme === 'true' ? 'dark' : 'light'
}

export default createVuetify({
  theme: {
    defaultTheme: getDefaultTheme(),
    themes: {
      light: {
        colors: {
          secondary: '#48A9A6',   
        },
      },
      dark: {
        colors: {
          primary: '#2196F3',
          secondary: '#00897B', 
          warning: '#F57C00',   
          info: '#1565C0',
        },
      },
    },
  }
})
