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
                                                mdi-account-heart
                                            </v-icon>
                                            <div>
                                                <h2 class="text-h4 font-weight-bold text-primary">Patient Management
                                                </h2>
                                                <p class="text-subtitle-1 text-medium-emphasis mb-0">
                                                    Manage all patients in the system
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
                                                    :color="isDark ? 'primary' : 'primary'"
                                                    @click="addPatient"
                                                    class="font-weight-bold ml-"
                                                >
                                                    Add patient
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
                                                    @click="refreshPatients"
                                                    min-width="200"
                                                    :loading="store.loading"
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
                                                            >mdi-account-heart</v-icon>
                                                            <div>
                                                                <div class="text-h6 font-weight-bold">{{ patientCount }}
                                                                </div>
                                                                <div class="text-caption">Total patients</div>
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
                                                            >mdi-link</v-icon>
                                                            <div>
                                                                <div class="text-h6 font-weight-bold">{{
                                                                    store.assignedCount }}</div>
                                                                <div class="text-caption">Assigned</div>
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
                                                            >mdi-link-off</v-icon>
                                                            <div>
                                                                <div class="text-h6 font-weight-bold">{{
                                                                    store.unassignedCount }}</div>
                                                                <div class="text-caption">Unassigned</div>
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
                                            <span class="text-h6">Patient List</span>
                                            <v-spacer></v-spacer>

                                            <div style="width: 300px;">
                                                <v-text-field
                                                    v-model="search"
                                                    label="Search patients..."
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
                                                :items="patientsWithDescriptions"
                                                :search="search"
                                                :loading="store.loading"
                                                loading-text="Loading patients..."
                                                no-data-text="No patients found"
                                                items-per-page-text="Items per page:"
                                                class="elevation-0 custom-data-table"
                                                @click:row="openEditDialog"
                                                hover
                                            >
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
                                                            <div class="font-weight-medium">{{ item.firstname }} {{
                                                                item.lastname }}</div>
                                                        </div>
                                                    </div>
                                                </template>

                                                <template v-slot:item.lastname="{ item }">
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

                                                <template v-slot:item.admissionDate="{ item }">
                                                    <div class="d-flex align-center">
                                                        <v-icon
                                                            size="16"
                                                            class="mr-2"
                                                            color="medium-emphasis"
                                                        >mdi-calendar-clock</v-icon>
                                                        {{ formatDate(item.admissionDate) }}
                                                    </div>
                                                </template>

                                                <template v-slot:item.assignedClient="{ item }">
                                                    <div class="d-flex align-center">
                                                        <v-chip
                                                            :color="item.assignedClient && item.assignedClient !== 'Unassigned' ? 'secondary' : 'warning'"
                                                            variant="elevated"
                                                            size="small"
                                                            :prepend-icon="item.assignedClient && item.assignedClient !== 'Unassigned' ? 'mdi-link' : 'mdi-link-off'"
                                                        >
                                                            {{ item.assignedClient || 'Unassigned' }}
                                                        </v-chip>
                                                        <v-tooltip v-if="item.assignedClientDescription" activator="parent" location="bottom">
                                                            {{ item.assignedClientDescription }}
                                                        </v-tooltip>
                                                    </div>
                                                </template>
                                                <template v-slot:item.actions="{ item }">
                                                    <div class="d-flex ga-2 justify-end">
                                                        <v-tooltip text="Edit patient">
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

                                                        <v-tooltip text="Unassign device">
                                                            <template v-slot:activator="{ props }">
                                                                <v-btn
                                                                    v-bind="props"
                                                                    icon
                                                                    size="small"
                                                                    variant="text"
                                                                    color="warning"
                                                                    @click.stop="openUnassignDialog(item.id)"
                                                                    :disabled="item.assignedClient === 'Unassigned' || !item.assignedClient"
                                                                >
                                                                    <v-icon size="20">mdi-link-off</v-icon>
                                                                </v-btn>
                                                            </template>
                                                        </v-tooltip>

                                                        <v-tooltip text="Delete patient">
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
                                                        Delete patient
                                                    </v-card-title>
                                                    <v-card-text>
                                                        <div class="text-body-1">
                                                            Are you sure you want to delete this patient?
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

                                            <v-dialog
                                                v-model="unassignDialog"
                                                max-width="450"
                                            >
                                                <v-card>
                                                    <v-card-title class="d-flex align-center text-h6">
                                                        <v-icon
                                                            color="warning"
                                                            class="mr-3"
                                                        >mdi-link-off</v-icon>
                                                        Unassign device
                                                    </v-card-title>
                                                    <v-card-text>
                                                        <div class="text-body-1">
                                                            Are you sure you want to unassign the device from this
                                                            patient?
                                                        </div>
                                                        <v-alert
                                                            type="info"
                                                            variant="tonal"
                                                            class="mt-3"
                                                            density="compact"
                                                        >
                                                            The device will become available for assignment
                                                        </v-alert>
                                                    </v-card-text>
                                                    <v-card-actions class="px-4 pb-4 justify-center">
                                                        <v-btn
                                                            variant="text"
                                                            @click="unassignDialog = false"
                                                            class="mr-2"
                                                        >
                                                            Cancel
                                                        </v-btn>
                                                        <v-btn
                                                            color="warning"
                                                            variant="elevated"
                                                            @click="confirmUnassign"
                                                            class="ml-2"
                                                        >
                                                            Unassign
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
                                    {{ isEditing ? 'Edit patient' : 'Add new patient' }}
                                </v-card-title>

                                <v-divider></v-divider>

                                <v-form ref="patientForm">
                                    <v-card-text class="pa-6">
                                        <v-row>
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
                                                    :rules="dateRules"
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
                                                    label="Admission Date *"
                                                    :model-value="record.admissionDate ? formatDate(record.admissionDate) : ''"
                                                    prepend-inner-icon="mdi-calendar-clock"
                                                    variant="outlined"
                                                    readonly
                                                    clearable
                                                    :rules="admissionDateRules"
                                                    @click="admissionDatePickerOpen = true"
                                                    @click:prepend-inner="admissionDatePickerOpen = true"
                                                    @click:clear="record.admissionDate = null; admissionDatePickerOpen = false"
                                                    required
                                                ></v-text-field>
                                            </v-col>

                                            <v-col cols="12">
                                                <v-autocomplete
                                                    label="Assign Client"
                                                    v-model="record.assignedClient"
                                                    :items="clientOptions"
                                                    variant="outlined"
                                                    prepend-inner-icon="mdi-link"
                                                    clearable
                                                    placeholder="Select a client or leave empty"
                                                    item-title="title"
                                                    item-value="value"
                                                >
                                                    <template v-slot:item="{ props, item }">
                                                        <v-list-item
                                                            v-bind="props"
                                                            :title="item.raw.title"
                                                            :subtitle="item.raw.description"
                                                        ></v-list-item>
                                                    </template>
                                                </v-autocomplete>
                                            </v-col>
                                        </v-row>

                                        <v-alert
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
                                        :loading="store.loading"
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

                        <v-dialog
                            v-model="admissionDatePickerOpen"
                            max-width="400"
                        >
                            <v-card>
                                <v-card-title class="text-center">Select Admission Date</v-card-title>
                                <v-date-picker
                                    v-model="record.admissionDate"
                                    @update:model-value="admissionDatePickerOpen = false"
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
    import Sidebar from '@/components/Sidebar.vue'
    import { ref, computed, watch, onMounted } from 'vue'
    import { usePatientStore } from '@/stores/patientStore'
    import { useNotificationStore } from '@/stores/notificationStore'
    import { useClientStore } from '@/stores/clientStore'
    import { useRoute } from 'vue-router'
    import { useTheme } from 'vuetify'

    const store = usePatientStore()
    const isEditing = ref(false)
    const dialog = ref(false)
    const deleteDialog = ref(false)
    const unassignDialog = ref(false)
    const selectedItemId = ref(null)
    const search = ref('')
    const dateOfBirthPickerOpen = ref(false)
    const admissionDatePickerOpen = ref(false)
    const patientForm = ref(null)
    const notificationStore = useNotificationStore()
    const clientStore = useClientStore()
    const patientCount = computed(() => store.patients.length)
    const route = useRoute()
    const theme = useTheme()
    const isDark = computed(() => theme.global.name.value === 'dark')

    const headers = [
        { title: 'Patient', key: 'firstname', width: '250px' },
        { title: '', key: 'lastname', sortable: false, width: '0px' },
        { title: 'Date of Birth', key: 'dateOfBirth', value: item => formatDate(item.dateOfBirth), width: '170px' },
        { title: 'Admission Date', key: 'admissionDate', value: item => formatDate(item.admissionDate), width: '170px' },
        { title: 'Assigned Client', key: 'assignedClient', value: item => { return item.assignedClient || 'Unassigned' }, width: '0px' },
        { title: 'Actions', key: 'actions', align: 'end', sortable: false, width: '150px' },
    ];

    const DEFAULT_RECORD = {
        firstname: '',
        lastname: '',
        dateOfBirth: null,
        admissionDate: null,
        assignedClient: null,
    }
    const record = ref({ ...DEFAULT_RECORD })

    watch(dialog, (val) => {
        if (!val) {
            if (patientForm.value) {
                patientForm.value.resetValidation();
            }
        }
    });

    const patientsWithDescriptions = computed(() => {
        return store.patients.map(patient => {
            if (!patient.assignedClient) return patient;
            
            const client = clientStore.clients.find(c => 
            c.id === patient.assignedClient || c.username === patient.assignedClient
            );
            
            return {
            ...patient,
            assignedClientDescription: client?.description || 'No description'
            };
        });
        });

    const clientOptions = computed(() => {
        let editingPatientAssignedClientUsername = null;
        if (isEditing.value && record.value.assignedClient) {
            const assignedClientObj = clientStore.clients.find(c => c.id === record.value.assignedClient);
            if (assignedClientObj) {
                editingPatientAssignedClientUsername = assignedClientObj.username;
            } else {
                editingPatientAssignedClientUsername = record.value.assignedClient;
            }
        }
        const unavailableClientUsernames = new Set();
        store.patients.forEach(patient => {
            if (patient.assignedClient && patient.assignedClient !== editingPatientAssignedClientUsername) {
                unavailableClientUsernames.add(patient.assignedClient);
            }
        });
        
        const filteredClients = clientStore.clients
            .filter(client => !unavailableClientUsernames.has(client.username))
            .map(client => ({
                title: client.username,
                value: client.id,
                description: client.description || 'No description' // Hinzufügen der Beschreibung
            }));
        
        return filteredClients;
    });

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

    const formatDate = (dateValue) => {
        if (!dateValue) {
            return '';
        }
        const d = dateValue instanceof Date ? dateValue : new Date(dateValue);

        if (isNaN(d.getTime())) {
            return '';
        }

        const day = String(d.getDate()).padStart(2, '0');
        const month = String(d.getMonth() + 1).padStart(2, '0');
        const year = d.getFullYear();
        return `${day}.${month}.${year}`;
    };

    const dateRules = computed(() => {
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

                return selectedDate <= today || 'Date cannot be in the future';
            },
        ];
    });

    const parseDateValue = (value) => {
        if (!value) return null;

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

        return isNaN(selectedDate.getTime()) ? null : selectedDate;
    };

    const admissionDateRules = computed(() => {
        const rules = [...dateRules.value];

        rules.push(value => {
            if (!record.value.dateOfBirth || !value) return true;

            const birthDate = parseDateValue(record.value.dateOfBirth);
            const admissionDate = parseDateValue(value);

            if (!birthDate || !admissionDate) return 'Invalid date format';

            birthDate.setHours(0, 0, 0, 0);
            admissionDate.setHours(0, 0, 0, 0);

            return admissionDate >= birthDate || 'Must not be before date of birth';
        });

        return rules;
    });

    function addPatient() {
        isEditing.value = false
        record.value = { ...DEFAULT_RECORD, dateOfBirth: null, admissionDate: null }
        dialog.value = true
        if (patientForm.value) {
            patientForm.value.resetValidation();
        }
    }

    const nameRules = [
        value => !!value || 'This field is required',
        value => {
            const nameRegex = /^[a-zA-ZäöüÄÖÜß\s-]*$/;
            return nameRegex.test(value) || 'Invalid characters';
        }
    ];

    async function save() {
        const { valid } = await patientForm.value.validate();

        if (!valid) {
            notificationStore.showSnackbar('Please correct the highlighted fields', 'warning');
            return;
        }

        const patientDataToSave = { ...record.value };

        if (patientDataToSave.dateOfBirth) {
            const d = new Date(patientDataToSave.dateOfBirth);
            patientDataToSave.dateOfBirth = `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
        }

        if (patientDataToSave.admissionDate) {
            const d = new Date(patientDataToSave.admissionDate);
            patientDataToSave.admissionDate = `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')}`;
        }

        try {
            const patientName = `${record.value.firstname} ${record.value.lastname}`;
            if (isEditing.value) {
                await store.updatePatient(record.value.id, patientDataToSave);
                notificationStore.showSnackbar('Patient successfully updated', 'success');
            } else {
                await store.addPatient(patientDataToSave);
                notificationStore.showSnackbar('Patient successfully added', 'success');
            }
            dialog.value = false;
            patientForm.value.resetValidation();
        } catch (error) {
            console.error('Failed to save patient:', error);
            notificationStore.showSnackbar(error.response?.data?.message || 'Error saving patient', 'error');
        }
    }

    async function confirmDelete() {
        try {
            await store.deletePatient(selectedItemId.value);
            notificationStore.showSnackbar('Patient successfully deleted', 'success');
            deleteDialog.value = false
        } catch (error) {
            console.error('Failed to delete patient:', error)
            notificationStore.showSnackbar(error.response?.data?.message || 'Error deleting patient', 'error');
        }
    }

    function openDeleteDialog(id) {
        selectedItemId.value = id
        deleteDialog.value = true
    }

    function openUnassignDialog(id) {
        selectedItemId.value = id;
        unassignDialog.value = true;
    }

    async function confirmUnassign() {
        unassignDialog.value = false;
        try {
            await store.unassignDeviceFromPatient(selectedItemId.value);
            notificationStore.showSnackbar('Device unassigned successfully', 'success');
        } catch (error) {
            console.error('Failed to unassign device:', error);
            let errorMessage = 'Error unassigning device';
            if (error.message) {
                errorMessage = error.message;
            } else if (error.response?.data?.message) {
                errorMessage = error.response.data.message;
            }
            
            notificationStore.showSnackbar(errorMessage, 'error');
        }
    }

    function edit(id) {
        const existing = store.patients.find(c => c.id === id);
        if (existing) {
            record.value = {
                id: existing.id,
                firstname: existing.firstname,
                lastname: existing.lastname,
                dateOfBirth: existing.dateOfBirth ? new Date(existing.dateOfBirth) : null,
                admissionDate: existing.admissionDate ? new Date(existing.admissionDate) : null,
                assignedClient: existing.assignedClient || null
            };
            isEditing.value = true;
            dialog.value = true;
        }
    }

    async function refreshPatients() {
        try {
            await store.fetchPatients();
            notificationStore.showSnackbar('Patient list has been refreshed', 'success');
        } catch (error) {
            console.error('Error refreshing patients list', error)
            notificationStore.showSnackbar('Error refreshing patient list', 'error');
        }
    }

    onMounted(async () => {
        try {
            await clientStore.fetchAllClients();
        } catch (error) {
            console.error('Error fetching clients:', error)
            notificationStore.showSnackbar('Failed to load clients. ' + (error.response?.data?.message || error.message), 'error');
        }
        try {
            await store.fetchPatients();
            if (route.query.patientName) {
                search.value = route.query.patientName;
            }
        } catch (error) {
            console.error('Error fetching patients:', error);
            notificationStore.showSnackbar('Failed to load patients. ' + (error.response?.data?.message || error.message), 'error');
        }
    });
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
        padding-right: 75px !important;
    }

    :deep(.v-data-table__tbody .v-data-table__tr) {
        cursor: pointer;
    }
</style>