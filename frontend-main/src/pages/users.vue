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
                        mdi-account-group
                      </v-icon>
                      <div>
                        <h2 class="text-h4 font-weight-bold text-primary">User Management</h2>
                        <p class="text-subtitle-1 text-medium-emphasis mb-0">
                          Manage all users of the system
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
                          prepend-icon="mdi-account-plus"
                          variant="elevated"
                          color="primary"
                          @click="add"
                          class="font-weight-bold"
                        >
                          Add user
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
                          @click="refreshUsers"
                          min-width="200"
                          :loading="userStore.loading"
                        >
                          Refresh list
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
                              >mdi-account-multiple</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ userStore.users.length }}</div>
                                <div class="text-caption">Total users</div>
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
                              >mdi-shield-crown</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ adminCount }}</div>
                                <div class="text-caption">Administrators</div>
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
                              >mdi-doctor</v-icon>
                              <div>
                                <div class="text-h6 font-weight-bold">{{ physicianCount }}</div>
                                <div class="text-caption">Physicians</div>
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
                      >mdi-table-account</v-icon>
                      <span class="text-h6">User List</span>
                      <v-spacer></v-spacer>

                      <div style="width: 300px;">
                        <v-text-field
                          v-model="search"
                          label="Search users..."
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
                        :items="userStore.users"
                        :search="search"
                        :loading="userStore.loading"
                        loading-text="Loading users..."
                        no-data-text="No users found"
                        items-per-page-text="Items per page:"
                        class="elevation-0 custom-data-table"
                        @click:row="openEditDialog"
                        hover
                      >
                        <template v-slot:item.role="{ item }">
                          <v-chip
                            :color="getRoleColor(item.role)"
                            variant="elevated"
                            size="small"
                            :prepend-icon="getRoleIcon(item.role)"
                          >
                            {{ item.role }}
                          </v-chip>
                        </template>

                        <template v-slot:item.firstname="{ item }">
                          <div class="d-flex align-center">
                            <v-avatar
                              :color="getAvatarColor(item.firstname)"
                              size="32"
                              class="mr-3"
                            >
                              <span class="text-white font-weight-bold">
                                {{ getInitials(item.firstname, item.lastname) }}
                              </span>
                            </v-avatar>
                            <div>
                              <div class="font-weight-medium">{{ item.firstname }} {{ item.lastname }}</div>
                              <div class="text-caption text-medium-emphasis">{{ item.username }}</div>
                            </div>
                          </div>
                        </template>

                        <template v-slot:item.lastname="{ item }">
                        </template>

                        <template v-slot:item.username="{ item }">
                        </template>

                        <template v-slot:item.dateOfBirth="{ item }">
                          <div class="d-flex align-center">
                            <v-icon
                              size="16"
                              class="mr-2"
                              color="medium-emphasis"
                            >mdi-calendar</v-icon>
                            {{ formatDate(item.dateOfBirth) }}
                          </div>
                        </template>

                        <template v-slot:item.actions="{ item }">
                          <div class="d-flex ga-2 justify-end">
                            <v-tooltip text="Edit user">
                              <template v-slot:activator="{ props }">
                                <v-btn
                                  v-bind="props"
                                  icon
                                  size="small"
                                  variant="text"
                                  color="primary"
                                  @click.stop="edit(item.id)"
                                >
                                  <v-icon size="20">mdi-pencil</v-icon>
                                </v-btn>
                              </template>
                            </v-tooltip>

                            <v-tooltip text="Delete user">
                              <template v-slot:activator="{ props }">
                                <v-btn
                                  v-bind="props"
                                  icon
                                  size="small"
                                  variant="text"
                                  color="error"
                                  @click.stop="openDeleteDialog(item.id)"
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
                            Delete user
                          </v-card-title>
                          <v-card-text>
                            <div class="text-body-1">
                              Are you sure you want to delete this user?
                            </div>
                            <v-alert
                              type="warning"
                              variant="tonal"
                              class="mt-3"
                              density="compact"
                            >
                              This action cannot be undone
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
                    {{ isEditing ? 'mdi-account-edit' : 'mdi-account-plus' }}
                  </v-icon>
                  {{ isEditing ? 'Edit user' : 'Add new user' }}
                </v-card-title>

                <v-divider></v-divider>

                <v-form ref="userForm">
                  <v-card-text class="pa-6">
                    <v-row>
                      <v-col cols="12">
                        <v-select
                          label="Role *"
                          :items="roleItems"
                          :rules="[value => !!value || 'Role is required']"
                          v-model="record.role"
                          variant="outlined"
                          prepend-inner-icon="mdi-shield-account"
                          required
                        ></v-select>
                      </v-col>

                      <v-col
                        cols="12"
                        md="6"
                      >
                        <v-text-field
                          label="First Name *"
                          v-model="record.firstname"
                          :rules="nameRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-account"
                          required
                        ></v-text-field>
                      </v-col>

                      <v-col
                        cols="12"
                        md="6"
                      >
                        <v-text-field
                          label="Last Name *"
                          v-model="record.lastname"
                          :rules="nameRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-account"
                          required
                        ></v-text-field>
                      </v-col>

                      <v-col
                        cols="12"
                        md="6"
                      >
                        <v-text-field
                          label="Date of Birth *"
                          :model-value="record.dateOfBirth ? formatDate(record.dateOfBirth) : ''"
                          prepend-inner-icon="mdi-calendar"
                          variant="outlined"
                          readonly
                          clearable
                          :rules="dateOfBirthRules"
                          @click="dateOfBirthPickerOpen = true"
                          @click:prepend-inner="dateOfBirthPickerOpen = true"
                          @click:clear="record.dateOfBirth = null; dateOfBirthPickerOpen = false"
                          required
                        ></v-text-field>
                      </v-col>

                      <v-col
                        cols="12"
                        md="6"
                      >
                        <v-text-field
                          label="Username *"
                          v-model="record.username"
                          :rules="usernameRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-account-circle"
                          required
                        ></v-text-field>
                      </v-col>

                      <v-col cols="12">
                        <v-text-field
                          :type="showPassword ? 'text' : 'password'"
                          :label="isEditing ? 'New Password (optional)' : 'Password *'"
                          v-model="record.password"
                          :rules="isEditing ? [] : passwordRules"
                          variant="outlined"
                          prepend-inner-icon="mdi-lock"
                          :append-inner-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
                          @click:append-inner="showPassword = !showPassword"
                          :required="!isEditing"
                        ></v-text-field>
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
                    :loading="userStore.loading"
                    class="ml-2"
                  >
                    {{ isEditing ? 'Update' : 'Create' }}
                  </v-btn>
                </v-card-actions>
              </v-card>
            </v-dialog>

            <v-dialog
              v-model="dateOfBirthPickerOpen"
              max-width="400"
            >
              <v-card>
                <v-card-title class="text-center">Select Date of Birth</v-card-title>
                <v-date-picker
                  v-model="record.dateOfBirth"
                  @update:model-value="dateOfBirthPickerOpen = false"
                  color="primary"
                  width="100%"
                ></v-date-picker>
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
import { useUserStore } from '@/stores/userStore'
import { ref, onMounted, computed } from 'vue'
import { useNotificationStore } from '@/stores/notificationStore'
import { useAuthStore } from '@/stores/authStore'

const userStore = useUserStore()
const isEditing = ref(false)
const dialog = ref(false)
const deleteDialog = ref(false)
const selectedItemId = ref(null)
const search = ref('')
const dateOfBirthPickerOpen = ref(false)
const showPassword = ref(false)
const notificationStore = useNotificationStore()
const authStore = useAuthStore()
const userForm = ref(null);

onMounted(async () => {
  try {
    await userStore.fetchAllUsers()
  } catch (error) {
    console.error('Error fetching users:', error)
    notificationStore.showSnackbar('Failed to load users. ' + (error.response?.data?.message || error.message), 'error');
  }
})

const adminCount = computed(() => 
  userStore.users.filter(user => user.role === 'Admin').length
)

const physicianCount = computed(() => 
  userStore.users.filter(user => user.role === 'Physician').length
)

const headers = [
  { title: 'Role', key: 'role', align: 'start', width: '120px' },
  { title: 'User', key: 'firstname', width: '250px' },
  { title: '', key: 'lastname', sortable: false, width: '0px' },
  { title: 'Date of Birth', key: 'dateOfBirth', value: item => formatDate(item.dateOfBirth), width: '150px'},
  { title: '', key: 'username', sortable: false, width: '0px' },
  { title: 'Actions', key: 'actions', align: 'end', sortable: false, width: '120px' },
]

const roleItems = [
  { title: 'Administrator', value: 'Admin' },
  { title: 'Physician', value: 'Physician' }
]

const DEFAULT_RECORD = {
  role: '',
  firstname: '',
  lastname: '',
  username: '',
  password: '',
  dateOfBirth: null
}

const record = ref({ ...DEFAULT_RECORD })

const nameRules = [
  value => !!value || 'This field is required',
  value => {
    const nameRegex = /^[a-zA-ZäöüÄÖÜß\s-]*$/;
    return nameRegex.test(value) || 'Invalid characters';
  }
];

  const usernameRules = [
    value => !!value || 'This field is required',
    value => {
      const nameRegex = /^[a-zA-ZäöüÄÖÜß0-9\s-]*$/;
      return nameRegex.test(value) || 'Invalid characters';
    }
  ];

const passwordRules = [
  value => !!value || 'Password is required',
  value => (value && value.length >= 6) || 'Password must be at least 6 characters long',
];

const dateOfBirthRules = computed(() => {
  return [
    value => !!value || 'This field is required',
    value => {
      if (!value) return true;
      
      let selectedDate;
      
      if (typeof value === 'string') {
        if (value.match(/^\d{4}-\d{2}-\d{2}$/)) {
          selectedDate = new Date(value + 'T00:00:00');
        }
        else if (value.match(/^\d{2}\.\d{2}\.\d{4}$/)) {
          const [day, month, year] = value.split('.');
          selectedDate = new Date(year, month - 1, day);
        }
        else if (value.match(/^\d{2}\/\d{2}\/\d{4}$/)) {
          selectedDate = new Date(value);
        }
        else {
          selectedDate = new Date(value);
        }
      } else {
        selectedDate = new Date(value);
      }

      if (isNaN(selectedDate.getTime())) {
        return 'Invalid date format';
      }

      const today = new Date();
      
      selectedDate.setHours(0, 0, 0, 0);
      today.setHours(0, 0, 0, 0);

      return selectedDate <= today || 'Date of birth cannot be in the future';
    },
  ];
});

function getRoleColor(role) {
  return role === 'Admin' ? 'secondary' : 'warning'
}

function getRoleIcon(role) {
  return role === 'Admin' ? 'mdi-shield-crown' : 'mdi-doctor'
}

  const openEditDialog = (event, { item }) => {
    edit(item.id);
  };

function getAvatarColor(name) {
  const colors = ['primary', 'secondary', 'success', 'info', 'warning', 'error']
  const index = name ? name.charCodeAt(0) % colors.length : 0
  return colors[index]
}

function getInitials(firstname, lastname) {
  const first = firstname ? firstname.charAt(0).toUpperCase() : ''
  const last = lastname ? lastname.charAt(0).toUpperCase() : ''
  return first + last
}

function add() {
  isEditing.value = false
  record.value = { ...DEFAULT_RECORD, dateOfBirth: null }
  dialog.value = true
}

const formatDate = (date) => {
  if (!date) return '';
  const d = date instanceof Date ? date : new Date(date);

  if (isNaN(d.getTime())) {
    return '';
  }

  const day = String(d.getDate()).padStart(2, '0');
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const year = d.getFullYear();
  return `${day}.${month}.${year}`;
};

async function save() {
  const { valid } = await userForm.value.validate();

  if (!valid) {
    notificationStore.showSnackbar('Please correct the highlighted fields', 'warning');
    return;
  }

  const userDataToSave = { ...record.value };

  if (userDataToSave.dateOfBirth) {
    const d = new Date(userDataToSave.dateOfBirth);
    userDataToSave.dateOfBirth = `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
  }

  try {
    if (isEditing.value) {
      const originalUser = userStore.users.find(u => u.id === userDataToSave.id);

      if (originalUser && originalUser.role === 'Admin') {
        notificationStore.showSnackbar("Admin accounts cannot be modified.", 'warning');
        dialog.value = false;
        return;
      }

      await userStore.updateUser(userDataToSave);
      notificationStore.showSnackbar('User successfully updated', 'success');
    } else {
      await userStore.addUser(userDataToSave);
      notificationStore.showSnackbar('User successfully added', 'success');
    }
    dialog.value = false;
    userForm.value.resetValidation(); 
  } catch (error) {
    console.error('Failed to save user:', error);
    notificationStore.showSnackbar(error.response?.data?.message || 'Error saving user', 'error');
  }
}

async function confirmDelete() {
  try {
    const userToDelete = userStore.users.find(u => u.id === selectedItemId.value);

    if (userToDelete && userToDelete.role === 'Admin') {
      if (userToDelete.username === authStore.username) {
        notificationStore.showSnackbar('You cannot delete your own admin account.', 'warning');
        deleteDialog.value = false;
        return;
      }
      else {
        notificationStore.showSnackbar("Admin accounts cannot be deleted.", 'warning');
        deleteDialog.value = false;
        return;
      }
    }

    if (userToDelete) {
      await userStore.deleteUser(selectedItemId.value, userToDelete.role)
      notificationStore.showSnackbar('User successfully deleted', 'success');
      deleteDialog.value = false
    } else {
      throw new Error('User to delete not found.');
    }
  } catch (error) {
    console.error('Failed to delete user:', error)
    notificationStore.showSnackbar(error.response?.data?.message || 'Error deleting user', 'error');
  }
}

function openDeleteDialog(id) {
  selectedItemId.value = id
  deleteDialog.value = true
}

function edit(id) {
  const existing = userStore.users.find(c => c.id === id);

  if (existing) {
    if (existing.role === 'Admin') {
      notificationStore.showSnackbar("Admin accounts cannot be modified.", 'warning');
      return;
    }

    record.value = {
      ...existing,
      password: '',
      dateOfBirth: existing.dateOfBirth ? new Date(existing.dateOfBirth) : null
    };
    isEditing.value = true;
    dialog.value = true;
  }
}

async function refreshUsers() {
  try {
    await userStore.fetchAllUsers();
    notificationStore.showSnackbar('User list has been refreshed', 'success');
  } catch (error) {
    console.error('Error refreshing users list', error)
    notificationStore.showSnackbar('Error refreshing user list', 'error');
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