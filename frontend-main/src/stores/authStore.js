import { defineStore } from 'pinia'
import axios from 'axios'

// backend sign in response is "24Hr" hardcoded?!? Naah I rather do this
function getExpirationFromToken(token) {
    if (!token) return null;

    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        return new Date(payload.exp * 1000);
    } catch (error) {
        console.error('Error parsing token:', error);
        return null;
    }
}

export const useAuthStore = defineStore('auth', {
    state: () => ({
        token: localStorage.getItem('token') || null,
        username: localStorage.getItem('username') || null,
        role: localStorage.getItem('role') || null, 
        isLoading: false,
        error: null
    }),
    actions: {
        async login(username, password) {
            this.isLoading = true;
            this.error = null;

            try {
                const response = await axios.post('http://localhost:8082/auth/signin', {
                    username: username,
                    password: password
                });

                this.token = response.data.token;
                this.username = username;
                this.role = response.data.role;

                localStorage.setItem('token', this.token);
                localStorage.setItem('username', username);
                localStorage.setItem('role', this.role);

                axios.defaults.headers.common['Authorization'] = `Bearer ${this.token}`;

                this.checkTokenValidity(); 
                return true;
            } catch (error) {
                this.error = error.response?.data?.message || 'No Connection';
                return false;
            } finally {
                this.isLoading = false;
            }
        },

        logout() {
            this.token = null;
            this.username = null;
            this.role = null;
            localStorage.removeItem('token');
            localStorage.removeItem('username');
            localStorage.removeItem('role');
            delete axios.defaults.headers.common['Authorization'];
        },

        checkTokenValidity() {
            if (!this.token) {
                this.logout();
                return false;
            }

            const expirationDate = getExpirationFromToken(this.token);

            if (!expirationDate || new Date() > expirationDate) {
                this.logout();
                return false;
            }

            return true;
        }
    },
    getters: {
        isAuthenticated: (state) => {
            if (!state.token) return false;

            const expirationDate = getExpirationFromToken(state.token);
            return expirationDate && new Date() < expirationDate;
        }
    }
});