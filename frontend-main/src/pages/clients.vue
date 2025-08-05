<template>
  <Sidebar />
  <v-container
    fluid
    class="fill-height pa-0"
  >
    <v-layout class="fill-height">
      <v-main
        class="d-flex justify-center align-center fill-height mx-auto"
        max-width="1200"
      >
        <div
          class="d-flex flex-column fill-height"
          style="width: 100%;"
        >
          <div style="flex: 1 1 70%; display: flex; justify-content: center; align-items: center;">
            <v-container
              fluid
              class="fill-height"
              min-height="500"
            >
              <v-row>
                <v-col
                  cols="12"
                  style="height: 15%;"
                >
                  <v-card
                    elevation="0"
                    min-height="140"
                    class="pa-4 mb-n3 bg-transparent"
                  >
                    <div class="d-flex align-center mb-3">
                      <v-icon
                        size="32"
                        color="primary"
                        class="mr-3"
                      >
                        mdi-raspberry-pi
                      </v-icon>
                      <div>
                        <h2 class="text-h4 font-weight-bold text-primary">Client Management</h2>
                        <p class="text-subtitle-1 text-medium-emphasis mb-0">
                          Manage all clients in the system
                        </p>
                      </div>
                    </div>

                    <v-row class="align-center">
                      <v-col
                        cols="12"
                        md="3"
                      >
                        <v-btn
                          min-width="200"
                          size="large"
                          prepend-icon="mdi-plus"
                          variant="elevated"
                          color="primary"
                          @click="add"
                          class="font-weight-bold"
                          :disabled="isNotAdmin"
                        >
                          Add Client
                        </v-btn>
                      </v-col>

                      <v-col
                        cols="12"
                        md="3"
                      >
                        <v-btn
                          size="large"
                          prepend-icon="mdi-refresh"
                          variant="outlined"
                          color="primary"
                          @click="refreshClients"
                          min-width="200"
                          :loading="clientStore.loading"
                        >
                          Refresh List
                        </v-btn>
                      </v-col>

                      <v-col
                        cols="12"
                        md="6"
                      >
                        <div class="d-flex ga-4">
                          <v-card
                            variant="elevated"
                            color="info"
                            class="flex-grow-1"
                            elevation="2"
                            width="135"
                          >
                            <v-card-text class="d-flex align-center pa-3">
                              <v-icon
                                size="32"
                                class="mr-3"
                              >mdi-laptop-account</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ clientStore.clients.length }}</div>
                                <div class="text-caption">Total Clients</div>
                              </div>
                            </v-card-text>
                          </v-card>

                          <v-card
                            variant="elevated"
                            color="secondary"
                            class="flex-grow-1"
                            elevation="2"
                            width="135"
                          >
                            <v-card-text class="d-flex align-center pa-3">
                              <v-icon
                                size="32"
                                class="mr-3"
                              >mdi-check-circle</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ clientStore.activeClientsCount }}</div>
                                <div class="text-caption">Active Clients</div>
                              </div>
                            </v-card-text>
                          </v-card>

                          <v-card
                            variant="elevated"
                            color="warning"
                            class="flex-grow-1"
                            elevation="2"
                            width="135"
                          >
                            <v-card-text class="d-flex align-center pa-3">
                              <v-icon
                                size="32"
                                class="mr-3"
                              >mdi-pause-circle</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ clientStore.inactiveClientsCount }}</div>
                                <div class="text-caption">Inactive Clients</div>
                              </div>
                            </v-card-text>
                          </v-card>
                        </div>
                      </v-col>
                    </v-row>
                  </v-card>
                </v-col>

                <v-col
                  cols="12"
                  style="height: 85%;"
                >
                  <v-card
                    elevation="3"
                    class="fill-height"
                    min-height="730"
                    max-height="730"
                  >
                    <v-card-title class="d-flex align-center pa-4">
                      <v-icon
                        class="mr-3"
                        color="primary"
                      >mdi-view-list</v-icon>
                      <span class="text-h6">Client List</span>
                      <v-spacer></v-spacer>

                      <div style="width: 300px;">
                        <v-text-field
                          v-model="search"
                          label="Search clients..."
                          prepend-inner-icon="mdi-magnify"
                          variant="outlined"
                          density="compact"
                          hide-details
                          clearable
                          single-line
                        ></v-text-field>
                      </div>
                    </v-card-title>

                    <v-divider></v-divider>

                    <v-sheet>
                      <v-data-table
                        :headers="headers"
                        :items="clientStore.clients"
                        :search="search"
                        :loading="clientStore.loading"
                        loading-text="Loading client data..."
                        no-data-text="No clients found"
                        items-per-page-text="Items per page:"
                        class="elevation-0 custom-data-table"
                        @click:row="openEditDialog"
                        hover
                      >
                        <template v-slot:item.status="{ item }">
                          <v-chip
                            :color="getStatusColor(item.status)"
                            variant="elevated"
                            size="small"
                            :prepend-icon="getStatusIcon(item.status)"
                          >
                            {{ item.status && item.status.toLowerCase() === 'active' ? 'Active' : 'Inactive' }}
                          </v-chip>
                        </template>

                        <template v-slot:item.username="{ item }">
                          <div class="d-flex align-center">
                            <v-avatar
                              :color="getAvatarColor(item.username)"
                              size="32"
                              class="mr-3"
                            >
                              <span class="text-white font-weight-bold">
                                {{ getInitials(item.username) }}
                              </span>
                            </v-avatar>
                            <div>
                              <div class="font-weight-medium">{{ item.username }}</div>
                              <div class="text-caption text-medium-emphasis">Client ID</div>
                            </div>
                          </div>
                        </template>

                        <template v-slot:item.description="{ item }">
                          <div class="d-flex align-center">
                            <v-icon
                              size="16"
                              class="mr-2"
                              color="medium-emphasis"
                            >mdi-text</v-icon>
                            <span class="text-truncate" style="max-width: 200px;" :title="item.description">
                              {{ item.description || 'No description' }}
                            </span>
                          </div>
                        </template>

                        <template v-slot:item.actions="{ item }">
                          <div class="d-flex ga-2 justify-end">
                            <v-tooltip :text="isNotAdmin ? 'Admin privileges required to edit clients' : 'Edit client'">
                              <template v-slot:activator="{ props }">
                                <v-btn
                                  v-bind="props"
                                  icon
                                  size="small"
                                  variant="text"
                                  color="primary"
                                  @click.stop="edit(item.id)"
                                  :disabled="isNotAdmin"
                                >
                                  <v-icon size="20">mdi-pencil</v-icon>
                                </v-btn>
                              </template>
                            </v-tooltip>

                            <v-tooltip
                              :text="isNotAdmin ? 'Admin privileges required to delete clients' : 'Delete client'"
                            >
                              <template v-slot:activator="{ props }">
                                <v-btn
                                  v-bind="props"
                                  icon
                                  size="small"
                                  variant="text"
                                  color="error"
                                  @click.stop="openDeleteDialog(item.id)"
                                  :disabled="isNotAdmin"
                                >
                                  <v-icon size="20">mdi-delete</v-icon>
                                </v-btn>
                              </template>
                            </v-tooltip>
                          </div>
                        </template>
                      </v-data-table>

                      <v-dialog
                        v-model="deleteDialog"
                        max-width="450"
                      >
                        <v-card>
                          <v-card-title class="d-flex align-center text-h6">
                            <v-icon
                              color="error"
                              class="mr-3"
                            >mdi-alert-circle</v-icon>
                            Delete Client
                          </v-card-title>
                          <v-card-text>
                            <div class="text-body-1">
                              Are you sure you want to delete this client?
                            </div>
                            <v-alert
                              type="warning"
                              variant="tonal"
                              class="mt-3"
                              density="compact"
                            >
                              This action cannot be undone!
                            </v-alert>
                          </v-card-text>
                          <v-card-actions class="px-4 pb-4 justify-center">
                            <v-btn
                              variant="text"
                              @click="deleteDialog = false"
                              class="mr-2"
                            >
                              Cancel
                            </v-btn>
                            <v-btn
                              color="error"
                              variant="elevated"
                              @click="confirmDelete"
                              class="ml-2"
                            >
                              Delete
                            </v-btn>
                          </v-card-actions>
                        </v-card>
                      </v-dialog>
                    </v-sheet>
                  </v-card>
                </v-col>
              </v-row>
            </v-container>

            <v-dialog
              v-model="dialog"
              max-width="600"
            >
              <v-card>
                <v-card-title class="d-flex align-center text-h6 pa-4">
                  <v-icon
                    color='primary'
                    class="mr-3"
                  >
                    {{ isEditing ? 'mdi-content-save-edit' : 'mdi-content-save-plus' }}
                  </v-icon>
                  {{ isEditing ? 'Edit Client' : 'Add New Client' }}
                </v-card-title>

                <v-divider></v-divider>

                <v-form ref="clientForm">
                  <v-card-text class="pa-6">
                    <v-row>
                      <v-col cols="12">
                        <v-text-field
                          label="Client ID *"
                          v-model="record.username"
                          :rules="usernameRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-identifier"
                          required
                          :disabled="isEditing"
                        ></v-text-field>
                      </v-col>

                      <v-col cols="12">
                        <v-textarea
                          label="Description"
                          v-model="record.description"
                          :rules="descriptionRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-text"
                          rows="3"
                          auto-grow
                          counter="500"
                          hint="Optional description for this client"
                        ></v-textarea>
                      </v-col>

                      <v-col cols="12">
                        <v-select
                          label="Status *"
                          :items="statusItems"
                          :rules="statusRules"
                          v-model="record.status"
                          variant="outlined"
                          prepend-inner-icon="mdi-toggle-switch"
                          required
                        ></v-select>
                      </v-col>
                    </v-row>

                    <v-alert
                      v-if="!isEditing"
                      type="info"
                      variant="tonal"
                      density="compact"
                      class="mt-4"
                    >
                      All fields marked with * are required.
                    </v-alert>
                  </v-card-text>
                </v-form>

                <v-divider></v-divider>

                <v-card-actions class="pa-4 justify-center">
                  <v-btn
                    variant="text"
                    @click="dialog = false"
                    class="mr-2"
                  >
                    Cancel
                  </v-btn>
                  <v-btn
                    color='primary'
                    variant="elevated"
                    @click="save"
                    :loading="clientStore.loading"
                    class="ml-2"
                  >
                    {{ isEditing ? 'Update' : 'Create' }}
                  </v-btn>
                </v-card-actions>
              </v-card>
            </v-dialog>
          </div>
        </div>
      </v-main>
    </v-layout>
  </v-container>
</template>

<script setup>
import Sidebar from '@/components/Sidebar.vue';
import { ref, onMounted, computed, nextTick } from 'vue';
import { useClientStore } from '@/stores/clientStore';
import { useNotificationStore } from '@/stores/notificationStore';
import { useAuthStore } from '@/stores/authStore';

const clientStore = useClientStore();
const authStore = useAuthStore();
const isEditing = ref(false);
const dialog = ref(false);
const deleteDialog = ref(false);
const selectedItemId = ref(null);
const search = ref('');
const notificationStore = useNotificationStore();
const clientForm = ref(null);

const isNotAdmin = computed(() => {
    return authStore.role !== 'ROLE_ADMIN';
});

onMounted(async () => {
  try {
    await clientStore.fetchAllClients();
  } catch (error) {
    console.error('Error fetching data:', error);
    notificationStore.showSnackbar('Failed to load data. ' + (error.response?.data?.message || error.message), 'error');
  }
});

const headers = [
  { title: 'Client ID', key: 'username', width: '300px' },
  { title: 'Description', key: 'description', width: '250px' },
  { title: 'Status', key: 'status', width: '120px' },
  { title: 'Actions', key: 'actions', align: 'end', sortable: false, width: '120px' },
];

const statusItems = [
  { title: 'Active', value: 'active' },
  { title: 'Inactive', value: 'inactive' }
];

const DEFAULT_RECORD = {
  id: null,
  username: '',
  description: '',
  status: '',
};

const record = ref({ ...DEFAULT_RECORD });

const usernameRules = [
  value => !!value || 'Client ID is required',
];

const descriptionRules = [
  value => !value || value.length <= 500 || 'Description must be 500 characters or less',
];

const statusRules = [
  value => !!value || 'Status is required',
];

function getStatusColor(status) {
  return status && String(status).toLowerCase() === 'active' ? 'secondary' : 'warning';
}

function getStatusIcon(status) {
  return status && String(status).toLowerCase() === 'active' ? 'mdi-check-circle' : 'mdi-pause-circle';
}

function getAvatarColor(name) {
  const colors = ['primary', 'secondary', 'success', 'info', 'warning', 'error'];
  const index = name ? name.charCodeAt(0) % colors.length : 0;
  return colors[index];
}

function getInitials(username) {
  if (!username) return '';
  return username.substring(0, 2).toUpperCase();
}

function add() {
  if (isNotAdmin.value) {
    notificationStore.showSnackbar('Admin privileges required to create clients', 'warning');
    return;
  }
  
  isEditing.value = false;
  record.value = { ...DEFAULT_RECORD };
  dialog.value = true;
}

  const openEditDialog = (event, { item }) => {
    edit(item.id);
  };

async function save() {
  if (isNotAdmin.value) {
    notificationStore.showSnackbar('Admin privileges required to modify clients', 'warning');
    return;
  }

  const { valid } = await clientForm.value.validate();

  if (!valid) {
    notificationStore.showSnackbar('Please correct the highlighted fields', 'warning');
    return;
  }

  try {
    const payload = {
      username: record.value.username,
      description: record.value.description || '',
      status: record.value.status,
    };

    if (isEditing.value) {
      payload.id = record.value.id;
      await clientStore.updateClient(payload);
      notificationStore.showSnackbar('Client updated successfully', 'success');
    } else {
      await clientStore.addClient(payload);
      notificationStore.showSnackbar('Client added successfully', 'success');
    }
    dialog.value = false;
    clientForm.value.resetValidation();
  } catch (error) {
    console.error('Failed to save client:', error);
    notificationStore.showSnackbar(error.response?.data?.message || 'Error saving client', 'error');
  }
}

async function confirmDelete() {
  if (isNotAdmin.value) {
    notificationStore.showSnackbar('Admin privileges required to delete clients', 'warning');
    return;
  }

  try {
    const clientToDelete = clientStore.clients.find(c => c.id === selectedItemId.value);
    
    if (clientToDelete && clientToDelete.status === 'active') {
      notificationStore.showSnackbar('Active clients cannot be deleted', 'warning');
      deleteDialog.value = false;
      return;
    }

    if (clientToDelete) {
      await clientStore.deleteClient(selectedItemId.value);
      notificationStore.showSnackbar('Client deleted successfully', 'success');
      deleteDialog.value = false;
    } else {
      throw new Error('Client to delete not found.');
    }
  } catch (error) {
    console.error('Failed to delete client:', error);
    notificationStore.showSnackbar(error.response?.data?.message || 'Error deleting client', 'error');
  }
}

function openDeleteDialog(id) {
  if (isNotAdmin.value) {
    notificationStore.showSnackbar('Admin privileges required to delete clients', 'warning');
    return;
  }
  
  selectedItemId.value = id;
  deleteDialog.value = true;
}

function edit(id) {
  if (isNotAdmin.value) {
    notificationStore.showSnackbar('Admin privileges required to edit clients', 'warning');
    return;
  }

  const existing = clientStore.clients.find(c => c.id === id);
  if (existing) {
    record.value = {
      id: existing.id,
      username: existing.username,
      description: existing.description || '',
      status: existing.status,
    };
    isEditing.value = true;
    dialog.value = true;
  }
}

async function refreshClients() {
  try {
    await clientStore.fetchAllClients();
    notificationStore.showSnackbar('Client list updated', 'success');
  } catch (error) {
    console.error('Error refreshing clients list', error);
    notificationStore.showSnackbar('Error refreshing client list', 'error');
  }
}
</script>

<style scoped>

  .custom-data-table :deep(tr > td:first-child) {
    padding-left: 30px !important;
  }

  .custom-data-table :deep(thead > tr > th:first-child) {
    padding-left: 35px !important;
  }


  .custom-data-table :deep(tr > td:last-child) {
    padding-right: 30px !important;
  }

  .custom-data-table :deep(thead > tr > th:last-child) {
    padding-right: 51px !important;
  }

  :deep(.v-data-table__tbody .v-data-table__tr) {
    cursor: pointer;
  }

</style>