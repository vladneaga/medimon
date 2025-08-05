<template>
    <Sidebar v-if="!isFullscreen" />
    <v-container
        v-if="isLoading"
        class="fill-height d-flex align-center justify-center"
    >
        <v-progress-circular
            indeterminate
            size="64"
        ></v-progress-circular>
    </v-container>
    <v-container
        fluid
        class="fill-height pa-0"
    >
        <v-layout class="fill-height">


            <v-main
                class="d-flex justify-center align-center fill-height mx-auto"
                max-width="1200"
            >
                <!-- we can remove d-flex later to have table adjust to its size -->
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

                                <!-- UPPER LAYER -->
                                <v-col
                                    cols="12"
                                    style="height: 15%;"
                                >
                                    <v-card
                                        elevation="0"
                                        class="pa-4 mb-n8 bg-transparent"
                                    >
                                        <div class="d-flex align-center mb-3">
                                            <v-icon
                                                size="32"
                                                color="primary"
                                                class="mr-3"
                                            >
                                                mdi-heart-pulse
                                            </v-icon>
                                            <div>
                                                <h2 class="text-h4 font-weight-bold text-primary">
                                                    Live-View
                                                </h2>
                                                <p class="text-subtitle-1 text-medium-emphasis mb-0">
                                                    Monitor vital parameters in real time
                                                </p>
                                            </div>
                                        </div>
                                    </v-card>
                                </v-col>

                                <!-- LOWER LAYER -->
                                <v-col
                                    cols="12"
                                    style="height: 85%;"
                                >
                                    <v-card
                                        :class="isFullscreen ? 'fullscreen-card' : ''"
                                        elevation="2"
                                        class="fill-height"
                                        min-width="725"
                                        ref="card"
                                    >
                                        <v-card variant="flat">
                                            <div
                                                class="position-relative d-flex align-center justify-center pa-4"
                                                style="min-height: 90px;"
                                            >
                                                <!-- Date of Birth -->
                                                <div
                                                    v-if="store.selectedPatient"
                                                    class="position-absolute left-0 ml-4"
                                                >
                                                    <p><v-icon
                                                            size="small"
                                                            class="mr-1"
                                                        >mdi-calendar</v-icon><strong> Date of Birth:</strong> {{
                                                        formatDate(store.selectedPatient.dateOfBirth) }}</p>
                                                    <p><v-icon
                                                            size="small"
                                                            class="mr-1"
                                                        >mdi-calendar-clock</v-icon><strong> Admission Date:</strong> {{
                                                        formatDate(store.selectedPatient.admissionDate) }}</p>
                                                    <p><v-icon
                                                            size="small"
                                                            class="mr-1"
                                                        >mdi-raspberry-pi</v-icon><strong> Client:</strong> {{
                                                        store.selectedPatient.assignedClient }}</p>
                                                </div>

                                                <!-- Patientname -->
                                                <div class="text-center">
                                                    <span
                                                        v-if="store.selectedPatient"
                                                        class="text-h4 font-weight-bold"
                                                    >
                                                        {{ store.selectedPatient.firstname }} {{
                                                        store.selectedPatient.lastname }}
                                                    </span>
                                                </div>

                                                <!-- Vollbild Button -->
                                                <div class="position-absolute right-0 mr-4">
                                                    <v-btn
                                                        :icon="isFullscreen ? 'mdi-fullscreen-exit' : 'mdi-fullscreen'"
                                                        size="x-large"
                                                        variant="text"
                                                        @click="toggleFullscreen"
                                                    ></v-btn>
                                                </div>
                                            </div>
                                            <v-sheet
                                                color="transparent"
                                                class="mt-2"
                                                :style="{
                                                    height: isFullscreen ? 'calc(100vh - 280px)' : '300px',
                                                    display: 'flex',
                                                    alignItems: 'center',
                                                    justifyContent: 'center'
                                                }"
                                            >
                                                <!-- Patient selected but no Client -->
                                                <div
                                                    v-if="store.selectedPatient && !store.selectedPatient.deviceId"
                                                    class="d-flex flex-column align-center justify-center py-16 mt-8"
                                                >
                                                    <v-icon
                                                        color="warning"
                                                        size="100"
                                                        class="mb-4"
                                                    >
                                                        mdi-alert-circle-outline
                                                    </v-icon>
                                                    <p class="text-h4 text-warning font-weight-bold mb-2">
                                                        No Client Assigned
                                                    </p>
                                                    <p class="text-h6 text-medium-emphasis">
                                                        Patient has no monitoring client assigned.
                                                    </p>
                                                    <v-btn
                                                        color="primary"
                                                        class="mt-4"
                                                        @click="openDeviceAssignment"
                                                        size="large"
                                                    >
                                                        <v-icon
                                                            icon="mdi-link"
                                                            class="mr-2"
                                                        ></v-icon>
                                                        Assign Client
                                                    </v-btn>
                                                </div>
                                                <!-- Canvas -->
                                                <FlowingECGCanvas
                                                    v-if="store.selectedPatient && store.selectedPatient.deviceId"
                                                    :gradient="['#f72047', '#ffd200', '#1feaea']"
                                                    :style="{ width: isFullscreen ? '80vw' : '1100px', height: isFullscreen ? '40vh' : '300px' }"
                                                    class="mt-16 pa-4"
                                                />
                                                <!-- No patient selected -->
                                                <div
                                                    v-if="!store.selectedPatient"
                                                    class="d-flex flex-column align-center justify-center py-16 mt-8"
                                                >
                                                    <v-icon
                                                        color="warning"
                                                        size="100"
                                                        class="mb-4"
                                                    >
                                                        mdi-account-question-outline
                                                    </v-icon>
                                                    <p class="text-h4 text-warning font-weight-bold mb-2">
                                                        No Patient Selected
                                                    </p>
                                                    <p class="text-h6 text-medium-emphasis mb-4">
                                                        Please select a patient to view live data
                                                    </p>
                                                    <v-btn
                                                        color="primary"
                                                        size="large"
                                                        @click="openPatientSelection"
                                                        prepend-icon="mdi-account-search"
                                                    >
                                                        Select Patient
                                                    </v-btn>
                                                </div>
                                            </v-sheet>
                                        </v-card>

                                        <v-row
                                            class="pa-14 mt-n5"
                                            justify="center"
                                            flex-nowrap
                                        >
                                            <!-- Pulse Card -->
                                            <v-col
                                                cols="3"
                                                sm="3"
                                            >
                                                <v-card
                                                    variant="flat"
                                                    class="text-center pa-4"
                                                    :class="{ 'alarm-border': hasAlarm('PULSE') && !alarmStore.dialogOpen }"
                                                    :style="{
                                                        minWidth: '180px',
                                                        cursor: hasAlarm('PULSE') ? 'pointer' : 'default',
                                                        pointerEvents: hasAlarm('PULSE') ? 'auto' : 'none'
                                                    }"
                                                    :hover="hasAlarm('PULSE')"
                                                    @click.stop="hasAlarm('PULSE') && openAlarmDialog()"
                                                    :ripple="hasAlarm('PULSE')"
                                                >
                                                    <div class="text-h2">{{ liveDataStore.pulse !== null ?
                                                        liveDataStore.pulse : '--' }} <span
                                                            class="text-body-1">bpm</span></div>
                                                    <div class="text-h6 text-medium-emphasis mt-1 mr-2">
                                                        <v-icon
                                                            icon="mdi-heart-pulse"
                                                            class="mr-2 text-red"
                                                        ></v-icon>
                                                        Pulse
                                                    </div>
                                                </v-card>
                                            </v-col>

                                            <v-col
                                                cols="3"
                                                sm="3"
                                            >
                                                <v-card
                                                    variant="flat"
                                                    class="text-center pa-4"
                                                    :class="{ 'alarm-border': hasAlarm('OXIMETRY') && !alarmStore.dialogOpen }"
                                                    :style="{
                                                        minWidth: '180px',
                                                        cursor: hasAlarm('OXIMETRY') ? 'pointer' : 'default',
                                                        pointerEvents: hasAlarm('OXIMETRY') ? 'auto' : 'none'
                                                    }"
                                                    :hover="hasAlarm('OXIMETRY')"
                                                    @click.stop="hasAlarm('OXIMETRY') && openAlarmDialog()"
                                                    :ripple="hasAlarm('OXIMETRY')"
                                                >
                                                    <div class="text-h2">{{ liveDataStore.oximetry !== null ?
                                                        liveDataStore.oximetry.toFixed(1) : '--' }}
                                                        <span class="text-body-1">%</span>
                                                    </div>

                                                    <div class="text-h6 text-medium-emphasis mt-1 ml-n5">
                                                        <v-icon
                                                            icon="mdi-water-percent"
                                                            class="text-blue"
                                                        ></v-icon>
                                                        Oximetry
                                                    </div>
                                                </v-card>
                                            </v-col>

                                            <v-col
                                                cols="3"
                                                sm="3"
                                            >
                                                <v-card
                                                    variant="flat"
                                                    class="text-center pa-4"
                                                    :class="{ 'alarm-border': hasAlarm('TEMPERATURE') && !alarmStore.dialogOpen }"
                                                    :style="{
                                                        minWidth: '180px',
                                                        cursor: hasAlarm('TEMPERATURE') ? 'pointer' : 'default',
                                                        pointerEvents: hasAlarm('TEMPERATURE') ? 'auto' : 'none'
                                                    }"
                                                    :hover="hasAlarm('TEMPERATURE')"
                                                    @click.stop="hasAlarm('TEMPERATURE') && openAlarmDialog()"
                                                    :ripple="hasAlarm('TEMPERATURE')"
                                                >
                                                    <div class="text-h2">{{ liveDataStore.temperature !== null ?
                                                        liveDataStore.temperature.toFixed(1) : '--' }}
                                                        <span class="text-body-1">°C</span>
                                                    </div>
                                                    <div class="text-h6 text-medium-emphasis mt-1 mr-4">
                                                        <v-icon
                                                            icon="mdi-thermometer"
                                                            class=" text-orange"
                                                        ></v-icon>
                                                        Temperature
                                                    </div>
                                                </v-card>
                                            </v-col>
                                        </v-row>
                                        <v-row>
                                            <v-col
                                                cols="12"
                                                class="text-center"
                                            >
                                                <v-btn
                                                    :color="buttonColor"
                                                    size="large"
                                                    variant="elevated"
                                                    class="px-4 ml-4 mr-4 mb-8 custom-threshold-btn"
                                                    @click="editThresholdsDialog.open(store.selectedPatient)"
                                                    :disabled="!store.selectedPatient"
                                                    prepend-icon="mdi-heart-cog"
                                                >
                                                    Manage Thresholds
                                                </v-btn>
                                                <v-btn
                                                    :color="buttonColor"
                                                    size="large"
                                                    variant="elevated"
                                                    class="px-4 mb-8"
                                                    @click="openPatientSelection"
                                                    prepend-icon="mdi-swap-horizontal"
                                                >
                                                    Change Patient
                                                </v-btn>
                                            </v-col>
                                        </v-row>
                                    </v-card>
                                </v-col>
                            </v-row>
                            <v-dialog
                                v-model="selectPatientDialog"
                                max-width="800"
                            >
                                <v-card>
                                    <v-card-title class="d-flex align-center justify-space-between py-3">
                                        <span class="text-h5 ml-3 mt-2 mb-n2">Select Patient</span>
                                        <v-btn
                                            icon="mdi-close"
                                            variant="text"
                                            density="comfortable"
                                            @click="selectPatientDialog = false"
                                        ></v-btn>
                                    </v-card-title>
                                    <v-card-text>
                                        <v-text-field
                                            v-model="search"
                                            label="Search patients"
                                            prepend-inner-icon="mdi-magnify"
                                            variant="outlined"
                                            class="mb-n4"
                                            clearable
                                        ></v-text-field>
                                        <v-data-table
                                            width="100%"
                                            :headers="patientHeaders"
                                            :search="search"
                                            :items="store.patients"
                                            @click:row="selectPatient"
                                            hover
                                            class="elevation-0 custom-data-table "
                                        >
                                            <template v-slot:item.firstname="{ item }">
                                                <div class="d-flex align-center justify-center">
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

                                            <template v-slot:item.dateOfBirth="{ item }">
                                                <div class="d-flex align-center justify-center">
                                                    <v-icon
                                                        size="16"
                                                        class="mr-2"
                                                        color="medium-emphasis"
                                                    >mdi-calendar</v-icon>
                                                    {{ formatDate(item.dateOfBirth) }}
                                                </div>
                                            </template>

                                            <template v-slot:item.admissionDate="{ item }">
                                                <div class="d-flex align-center justify-center">
                                                    <v-icon
                                                        size="16"
                                                        class="mr-2"
                                                        color="medium-emphasis"
                                                    >mdi-calendar-clock</v-icon>
                                                    {{ formatDate(item.admissionDate) }}
                                                </div>
                                            </template>
                                            <template v-slot:item.assignedClient="{ item }">
                                                <div class="d-flex justify-center">
                                                    <v-chip
                                                        :color="item.assignedClient && item.assignedClient !== 'Unassigned' ? 'secondary' : 'warning'"
                                                        variant="elevated"
                                                        size="small"
                                                        :prepend-icon="item.assignedClient ? 'mdi-link' : 'mdi-link-off'"
                                                    >
                                                        {{ item.assignedClient || 'Unassigned' }}
                                                    </v-chip>
                                                </div>
                                            </template>
                                        </v-data-table>

                                    </v-card-text>
                                    <v-card-actions>
                                        <v-row
                                            class="text-center mb-2 mt-n5"
                                            no-gutters
                                        >
                                            <v-col cols="12">
                                                <v-btn
                                                    @click="selectPatientDialog = false"
                                                    class="mr-2"
                                                >
                                                    Cancel
                                                </v-btn>
                                                <v-btn
                                                    color="error"
                                                    @click="clearSelection"
                                                    class="ml-2"
                                                >
                                                    <v-icon
                                                        icon="mdi-account-remove"
                                                        class="mr-2"
                                                    ></v-icon>
                                                    Select None
                                                </v-btn>
                                            </v-col>
                                        </v-row>

                                    </v-card-actions>
                                </v-card>

                            </v-dialog>
                        </v-container>
                    </div>
                </div>
            </v-main>
        </v-layout>
    </v-container>
    <EditThresholdsDialog ref="editThresholdsDialog" />
    <ShowHistoryDialog ref="showHistoryDialog" />
</template>

<script setup>
    import Sidebar from '@/components/Sidebar.vue'
    import { ref, computed } from 'vue'
    import { usePatientStore } from '@/stores/patientStore'
    import { onMounted, watch } from 'vue'
    import EditThresholdsDialog from '@/components/EditThresholdsDialog.vue'
    import ShowHistoryDialog from '@/components/DataHistoryDialog.vue'
    import { useNotificationStore } from '@/stores/notificationStore'
    import { useTheme } from 'vuetify' 
    import { useAlarmStore } from '@/stores/alarmStore'
    import { useLiveDataStore } from '@/stores/liveDataStore'
    import FlowingECGCanvas from '@/components/FlowingECGCanvas.vue'

    // view stuff
    const store = usePatientStore()
    const liveDataStore = useLiveDataStore()
    const selectPatientDialog = ref(false)
    const isFullscreen = ref(false)
    const card = ref(null) 
    const search = ref('')
    const editThresholdsDialog = ref(null)
    const showHistoryDialog = ref(null)
    const notificationStore = useNotificationStore()
    const theme = useTheme()
    const isDark = computed(() => theme.global.name.value === 'dark')
    const alarmStore = useAlarmStore()
    const isLoading = ref(true)

    const patientHeaders = [
        { title: 'Patient', key: 'firstname', width: '25%', align: 'center' },
        { title: 'Date of Birth', key: 'dateOfBirth', value: item => formatDate(item.dateOfBirth), width: '25%', align: 'center' },
        { title: 'Admission Date', key: 'admissionDate', value: item => formatDate(item.admissionDate), width: '25%', align: 'center' },
        { title: 'Client', key: 'assignedClient', value: item => item.assignedClient || 'Unassigned', width: '25%', align: 'center' }
   ]

   // fetch patients when opening the select patient dialog
   watch(selectPatientDialog, (newValue) => {
        if (newValue) { 
            store.fetchPatients();
        }
    });
    
    const openAlarmDialog = () => {
        alarmStore.openDialog()
    }

    const getAvatarColor = (name) => {
        const colors = ['primary', 'secondary', 'success', 'info', 'warning', 'error']
        const index = name ? name.charCodeAt(0) % colors.length : 0
        return colors[index]
    }

    const getInitials = (firstname, lastname) => {
        const first = firstname ? firstname.charAt(0).toUpperCase() : ''
        const last = lastname ? lastname.charAt(0).toUpperCase() : ''
        return first + last
    }

    const formatDate = (dateValue) => {
        if (!dateValue) {
            return '';
        }
        let date;
        if (typeof dateValue === 'string' || dateValue instanceof String) {
            date = new Date(dateValue);
        } else if (dateValue instanceof Date) {
            date = dateValue;
        } else {
            return '';
        }

        const day = String(date.getDate()).padStart(2, '0');
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const year = date.getFullYear();
        return `${day}.${month}.${year}`;
    };

    const selectPatient = (event, { item }) => {
        try {
        store.setSelectedPatient(item)
        selectPatientDialog.value = false
        notificationStore.showSnackbar(`Patient "${item.firstname} ${item.lastname}" selected`, 'success');
        } catch (error) {
            console.error('Failed to select patient', error)
            notificationStore.showSnackbar('Failed to select patient', 'error');
        }
    }

    const openPatientSelection = () => {
        selectPatientDialog.value = true
    }

    const clearSelection = () => {
        try {
            store.setSelectedPatient(null)
            selectPatientDialog.value = false
            notificationStore.showSnackbar('Cleared patient selection', 'info');
        } catch (error) {
            console.error('Failed to clear selection', error)
            notificationStore.showSnackbar('Failed to clear selection', 'error');
        }
    }

    const toggleFullscreen = () => {
        isFullscreen.value = !isFullscreen.value
        if (isFullscreen.value) {
            card.value?.$el.scrollIntoView({ behavior: 'smooth' })
        }
    }
    const hasAlarm = (parameter) => {
        if (!store.selectedPatient) return false
        return alarmStore.hasActiveAlarm(store.selectedPatient.id, parameter)
    }

    const buttonColor = computed(() =>
        isDark.value ? 'grey-darken-3' : 'grey'
    )

    onMounted(async () => {
        liveDataStore.oximetry = null;
        liveDataStore.temperature = null;
        liveDataStore.pulse = null;
        isLoading.value = true;
    
        try {
            const currentPatientId = store.selectedPatient?.id;
            await store.fetchPatients();
            const storedPatientId = localStorage.getItem('selectedPatientId');

            if (storedPatientId) {
                liveDataStore.connectWebSocket()
                const numericPatientId = parseInt(storedPatientId, 10);
                const validPatient = store.patients.find(p => p.id === numericPatientId);

                if (validPatient) {
                    if (currentPatientId !== validPatient.id) {
                        store.setSelectedPatient(validPatient);
                    }
                } else {
                    localStorage.removeItem('selectedPatientId');
                }
            }
        } catch (error) {
            console.error('Fehler beim Laden der Patienten:', error);
            notificationStore.showSnackbar('Failed to load patient data', 'error');
        } finally {
            isLoading.value = false;
        }
    });

    import { useRouter } from 'vue-router'
    const router = useRouter()
    const openDeviceAssignment = () => {
        notificationStore.showSnackbar('Redirected to Patient Management', 'info');
        router.push({
            path: '/patients',
            query: {
                patientName: `${store.selectedPatient.lastname}`
            }
        })
    }

</script>

<style scoped>
    .fullscreen-card {
        position: fixed !important;
        top: 0 !important;
        left: 0 !important;
        width: 100vw !important;
        height: 100vh !important;
        z-index: 9999 !important;
        overflow: auto !important;
    }

    .v-theme--dark .custom-threshold-btn.v-btn--disabled {
        background-color: rgba(var(--v-theme-on-surface), 0.1) !important;
        color: rgba(var(--v-theme-on-surface), 0.3) !important;
    }

    .alarm-border {
        outline: 2px solid red !important;
        outline-offset: -2px;
        animation: pulse 2s infinite;
        position: relative;
    }

    @keyframes pulse {
        0% {
            box-shadow: 0 0 0 0 rgba(255, 0, 0, 0.7);
        }

        70% {
            box-shadow: 0 0 0 15px rgba(255, 0, 0, 0);
        }

        100% {
            box-shadow: 0 0 0 0 rgba(255, 0, 0, 0);
        }
    }

    .v-card {
        min-height: 120px;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }

    .custom-data-table :deep(thead > tr > th:first-child) {
        padding-left: 60px !important;
    }

    .custom-data-table :deep(thead > tr > th:last-child) {
        padding-left: 35px !important;
    }

    .custom-data-table :deep(thead > tr > th:nth-child(2)) {
        padding-left: 40px !important;
    }

    .custom-data-table :deep(thead > tr > th:nth-child(3)) {
        padding-left: 38px !important;
    }

</style>