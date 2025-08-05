import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

const API_ADMIN_URL = 'http://localhost:8082/admins'
const API_PHYSICIAN_URL = 'http://localhost:8082/admins/physicians'

export const useUserStore = defineStore('users', () => {
  const admins = ref([])
  const physicians = ref([])

  const users = computed(() => [...admins.value, ...physicians.value]) 
  
  const selectedUser = ref(null)
  const loading = ref(false)
  const error = ref(null)

  async function fetchAllUsers() {
    loading.value = true
    try {
      const [adminsResponse, physiciansResponse] = await Promise.all([
        axios.get(API_ADMIN_URL),
        axios.get(API_PHYSICIAN_URL)
      ])
      
      admins.value = adminsResponse.data.map(admin => ({
        ...admin,
        role: 'Admin'
      }))
      
      physicians.value = physiciansResponse.data.map(physician => ({
        ...physician,
        role: 'Physician'
      }))
      
      error.value = null
    } catch (err) {
      error.value = err
      throw err
    } finally {
      loading.value = false
    }
  }

  async function addUser(userData) {
    try {
      let apiUrl
      
      if (userData.role === 'Admin') {
        apiUrl = API_ADMIN_URL
      } else {
        apiUrl = API_PHYSICIAN_URL
      }

      const requestData = {
        firstname: userData.firstname,
        lastname: userData.lastname,
        username: userData.username,
        password: userData.password,
        dateOfBirth: userData.dateOfBirth || null 
      }

      await axios.post(apiUrl, requestData, {
        headers: {
          'Content-Type': 'application/json'
        }
      })
      

      await fetchAllUsers(); 

      return true;

    } catch (err) {
      throw err
    }
  }

  async function updateUser(updatedUser) {
    try {
      let apiUrl;

      const requestData = {
        firstname: updatedUser.firstname,
        lastname: updatedUser.lastname,
        username: updatedUser.username,
        dateOfBirth: updatedUser.dateOfBirth || null 
      };

      if (updatedUser.password) {
        requestData.password = updatedUser.password;
      }

      if (updatedUser.role === 'Admin') {
        apiUrl = `${API_ADMIN_URL}/${updatedUser.id}`;
      } else {
        apiUrl = `${API_PHYSICIAN_URL}/${updatedUser.id}`;
      }

      await axios.patch(apiUrl, requestData, {
        headers: {
          'Content-Type': 'application/json'
        }
      });

      // await fetchAllUsers();
      return true;

    } catch (err) {
      throw err;
    }
  }

  async function deleteUser(id, role) {
    try {
      const apiUrl = role === 'Admin' 
        ? `${API_ADMIN_URL}/${id}`
        : `${API_PHYSICIAN_URL}/${id}`
      
      await axios.delete(apiUrl)
      
      // await fetchAllUsers();
      return true;

    } catch (err) {
      throw err
    }
  }

  function setSelectedUser(user) {
    selectedUser.value = user
  }

  return {
    admins,
    physicians,
    users,
    selectedUser,
    loading,
    error,
    fetchAllUsers,
    addUser,
    updateUser,
    deleteUser,
    setSelectedUser
  }
})