import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import axios from 'axios';

const API_GET_DEVICES_URL = 'http://localhost:8082/devices';
const API_ADMIN_DEVICES_URL = 'http://localhost:8082/admins/devices';

export const useClientStore = defineStore('clients', () => {
  const clients = ref([]);
  const selectedClient = ref(null);
  const loading = ref(false);
  const error = ref(null);

  const activeClientsCount = computed(() => {
    return clients.value.filter(client => client.status && String(client.status).toLowerCase() === 'active').length;
  });

  const inactiveClientsCount = computed(() => {
    return clients.value.filter(client => client.status && String(client.status).toLowerCase() === 'inactive').length;
  });

  async function fetchAllClients() {
    loading.value = true;
    try {
      const response = await axios.get(API_GET_DEVICES_URL);
      clients.value = response.data;
      error.value = null;
    } catch (err) {
      console.error('Error fetching devices from /devices:', err);
      error.value = err;
      throw err;
    } finally {
      loading.value = false;
    }
  }

  async function addClient(clientData) {
    try {
      const response = await axios.post(API_ADMIN_DEVICES_URL, clientData, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
      const newClient = response.data;
      clients.value.push(newClient);
      
    fetchAllClients();   

      return newClient;
    } catch (err) {
      console.error('Error adding device:', err);
      error.value = err;
      throw err;
    }
  }

  async function updateClient(updatedClient) {
    try {
      const apiUrl = `${API_ADMIN_DEVICES_URL}/${updatedClient.id}`;

      await axios.patch(apiUrl, updatedClient, {
        headers: {
          'Content-Type': 'application/json'
        }
      });

      const index = clients.value.findIndex(c => c.id === updatedClient.id);
      if (index !== -1) {
        clients.value[index] = { ...clients.value[index], ...updatedClient };
      }
    } catch (err) {
      console.error('Error while updating device:', err);
      error.value = err;
      throw err;
    }
  }

  async function deleteClient(id) {
    try {
      const apiUrl = `${API_GET_DEVICES_URL}/${id}`;
      await axios.delete(apiUrl);

      clients.value = clients.value.filter(client => client.id !== id);
      selectedClient.value = null;
    } catch (err) {
      console.error('Error while deleting the device:', err);
      error.value = err;
      throw err;
    }
  }

  function setSelectedClient(client) {
    selectedClient.value = client;
  }

  return {
    clients,
    selectedClient,
    loading,
    error,
    activeClientsCount,
    inactiveClientsCount,
    fetchAllClients,
    addClient,
    updateClient,
    deleteClient,
    setSelectedClient
  };
});