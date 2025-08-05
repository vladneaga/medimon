/**
 * main.js
 *
 * Bootstraps Vuetify and other plugins then mounts the App`
 */

// Plugins
import { registerPlugins } from '@/plugins'

// Components
import App from './App.vue'

import { createApp } from 'vue'

// Composables
// Styles
import 'unfonts.css'

import axios from 'axios'

const app = createApp(App)

registerPlugins(app)

axios.defaults.baseURL = 'https://localhost:8082/'
axios.defaults.withCredentials = true;

// auth
import { useAuthStore } from '@/stores/authStore' 
const authStore = useAuthStore()
authStore.checkTokenValidity()

if (authStore.token) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${authStore.token}`
} else {
    delete axios.defaults.headers.common['Authorization']
}


app.mount('#app')
