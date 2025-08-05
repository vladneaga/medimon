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
                                <!-- Thresholds Header -->
                                <v-col
                                    cols="12"
                                    style="height: 15%;"
                                >
                                    <v-card
                                        elevation="0"
                                        class="pa-4 mb-n6 bg-transparent"
                                    >
                                        <div class="d-flex align-center mb-3">
                                            <v-icon
                                                size="32"
                                                color="primary"
                                                class="mr-3"
                                            >
                                                mdi-heart-cog
                                            </v-icon>
                                            <div>
                                                <h2 class="text-h4 font-weight-bold text-primary">
                                                    Threshold Management
                                                </h2>
                                                <p class="text-subtitle-1 text-medium-emphasis mb-0">
                                                    Manage the thresholds of all patients in the system
                                                </p>
                                            </div>
                                        </div>
                                    </v-card>
                                </v-col>

                                <!-- Main Content -->
                                <v-col
                                    cols="12"
                                    style="height: 85%;"
                                >
                                    <v-card
                                        elevation="2"
                                        class="fill-height"
                                        min-height="730"
                                    >
                                        <!-- Default Thresholds Card -->
                                        <v-row class="pa-4 mt-n2 mb-n12">
                                            <v-col
                                                cols="12"
                                                class="d-flex justify-center"
                                            >
                                                <v-card
                                                    elevation="0"
                                                    class="px-8 py-2 rounded-pill bg-transparent text-primary"
                                                    min-width="250"
                                                    min-height="48"
                                                    style="cursor: not-allowed; pointer-events: none;"
                                                >
                                                    <div class="d-flex align-center justify-center">
                                                        <v-icon
                                                            icon="mdi-heart-cog"
                                                            class="mr-2"
                                                            size="32"
                                                        ></v-icon>
                                                        <span class="text-h4 font-weight-bold ">
                                                            Default Thresholds
                                                        </span>
                                                    </div>
                                                </v-card>
                                            </v-col>
                                        </v-row>

                                        <!-- Threshold Cards Row -->
                                        <v-row class="
                                                            pa-4
                                                            justify-center
                                                            mt-4
                                                            ml-2">
                                            <!-- Pulse Card -->
                                            <v-col cols="4">
                                                <v-card
                                                    class="pa-4"
                                                    elevation="2"
                                                    max-width="320"
                                                >
                                                    <div class="text-center text-body-1 font-weight-bold mb-4">
                                                        <v-icon
                                                            icon="mdi-heart-pulse"
                                                            class="mr-2 text-red"
                                                        ></v-icon>
                                                        Pulse
                                                        [bpm]
                                                    </div>
                                                    <div class="d-flex align-center justify-center">
                                                        <v-number-input
                                                            label="upper"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.pulse.upper"
                                                            :step="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mt-n2"
                                                        ></v-number-input>
                                                    </div>
                                                    <div class="d-flex align-center justify-center">
                                                        <v-number-input
                                                            label="lower"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.pulse.lower"
                                                            :step="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mb-n4"
                                                        ></v-number-input>
                                                    </div>
                                                </v-card>
                                            </v-col>

                                            <!-- Oximetry Card -->
                                            <v-col cols="4">
                                                <v-card
                                                    class="pa-4"
                                                    elevation="2"
                                                    max-width="320"
                                                >
                                                    <div class="text-center text-body-1 font-weight-bold mb-4">
                                                        <v-icon
                                                            icon="mdi-water-percent"
                                                            class="text-blue"
                                                        ></v-icon>
                                                        Oximetry
                                                        [%]
                                                    </div>
                                                    <div class="d-flex align-center justify-center">

                                                        <v-number-input
                                                            label="upper"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.oximetry.upper"
                                                            :step="0.1"
                                                            :precision="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mt-n2"
                                                        ></v-number-input>
                                                    </div>
                                                    <div class="d-flex align-center justify-center">

                                                        <v-number-input
                                                            label="lower"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.oximetry.lower"
                                                            :step="0.1"
                                                            :precision="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mb-n4"
                                                        ></v-number-input>
                                                    </div>
                                                </v-card>
                                            </v-col>

                                            <!-- Temperature Card -->
                                            <v-col cols="4">
                                                <v-card
                                                    class="pa-4"
                                                    elevation="2"
                                                    max-width="320"
                                                >
                                                    <div class="text-center text-body-1 font-weight-bold mb-4">
                                                        <v-icon
                                                            icon="mdi-thermometer"
                                                            class=" text-orange"
                                                        ></v-icon>
                                                        Temperature [°C]
                                                    </div>
                                                    <div class="d-flex align-center justify-center">
                                                        <v-number-input
                                                            label="upper"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.temperature.upper"
                                                            :step="0.1"
                                                            :precision="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mt-n2"
                                                        ></v-number-input>
                                                    </div>
                                                    <div class="d-flex align-center justify-center">
                                                        <v-number-input
                                                            label="lower"
                                                            density="comfortable"
                                                            v-model.number="localDefaults.temperature.lower"
                                                            :step="0.1"
                                                            :precision="1"
                                                            control-variant="split"
                                                            variant="outlined"
                                                            class="mx-2 mb-n4"
                                                        ></v-number-input>
                                                    </div>
                                                </v-card>
                                            </v-col>
                                        </v-row>
                                        <v-row class="pa-4 justify-center mt-n5">
                                            <v-col cols="auto">
                                                <v-btn
                                                    :color=buttonColor
                                                    @click="resetLocalChanges"
                                                    :disabled="isSaving"
                                                    min-height="40"
                                                    style="font-size: 0.96em;"
                                                >
                                                    <v-icon
                                                        icon="mdi-arrow-u-left-top"
                                                        class="mr-2"
                                                    ></v-icon>
                                                    Undo Changes
                                                </v-btn>
                                                <v-btn
                                                    color="secondary"
                                                    class="ml-4 text-body-"
                                                    @click="saveDefaultThresholds"
                                                    :loading="isSaving"
                                                    :disabled="isSaving"
                                                    style="font-size: 0.96em;"
                                                    min-width="190"
                                                    min-height="40"
                                                >
                                                    <v-icon
                                                        icon="
                                                    mdi-content-save"
                                                        class="mr-2"
                                                    ></v-icon>
                                                    Save Defaults
                                                </v-btn>

                                            </v-col>
                                        </v-row>
                                        <v-divider class="my-4"></v-divider>

                                        <!-- Custom Thresholds & Table Section -->
                                        <v-row class="mb-4 mt-4">
                                            <v-col
                                                cols="12"
                                                class="d-flex justify-center"
                                            >
                                                <v-card
                                                    elevation="0"
                                                    class="px-8 py-2 rounded-pill bg-transparent text-primary mb-n10"
                                                    min-width="250"
                                                    min-height="48"
                                                    style="cursor: not-allowed; pointer-events: none;"
                                                >
                                                    <div class="d-flex align-center justify-center">
                                                        <v-icon
                                                            icon="mdi-bell-cog"
                                                            class="mr-2"
                                                            size="32"
                                                        ></v-icon>
                                                        <span class="text-h4 font-weight-bold ">
                                                            Custom Thresholds
                                                        </span>
                                                    </div>
                                                </v-card>
                                            </v-col>
                                        </v-row>

                                        <v-card-title class="d-flex align-center pa-4">
                                            <v-icon
                                                class="mr-3"
                                                color="primary"
                                            >mdi-table-account</v-icon>
                                            <span class="text-h6">Patient List</span>
                                            <v-btn
                                                size="large"
                                                prepend-icon="mdi-refresh"
                                                variant="text"
                                                color="primary"
                                                @click="refreshPatients"
                                                width="170"
                                                class="ml-5"
                                                :loading="patientStore.loading"
                                            >
                                                Refresh list
                                            </v-btn>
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
                                                :items="patientStore.patients"
                                                :search="search"
                                                :loading="patientStore.loading"
                                                loading-text="Loading patients..."
                                                no-data-text="No patients found"
                                                class="elevation-0 custom-data-table"
                                                @click:row="openEditDialog"
                                                hover
                                            >
                                                <!-- Patient column -->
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

                                                <!-- Pulse column -->
                                                <template #item.pulse="{ item }">
                                                    <div class="d-flex align-center justify-start ml-n8">
                                                        <v-icon color="red-darken-3">mdi-chevron-up</v-icon>
                                                        <span
                                                            :class="{ 'font-weight-bold': item.customThresholds }"
                                                            class="mr-4"
                                                        >
                                                            {{ item.pulse?.upper || '-' }}
                                                        </span>
                                                        <v-icon color="red-darken-3">mdi-chevron-down</v-icon>
                                                        <span :class="{ 'font-weight-bold': item.customThresholds }">
                                                            {{ item.pulse?.lower || '-' }}
                                                        </span>
                                                    </div>
                                                </template>

                                                <!-- Oxygen column -->
                                                <template #item.oxygen="{ item }">
                                                    <div class="d-flex align-center justify-start">
                                                        <v-icon color="red-darken-3">mdi-chevron-up</v-icon>
                                                        <span
                                                            :class="{ 'font-weight-bold': item.customThresholds }"
                                                            class="mr-4"
                                                        >
                                                            {{ item.oximetry?.upper?.toFixed(1) || '-' }}
                                                        </span>
                                                        <v-icon color="red-darken-3">mdi-chevron-down</v-icon>
                                                        <span :class="{ 'font-weight-bold': item.customThresholds }">
                                                            {{ item.oximetry?.lower.toFixed(1) || '-' }}
                                                        </span>
                                                    </div>
                                                </template>

                                                <!-- Temperature column -->
                                                <template #item.temperature="{ item }">
                                                    <div class="d-flex align-center justify-start">
                                                        <v-icon color="red-darken-3">mdi-chevron-up</v-icon>
                                                        <span
                                                            :class="{ 'font-weight-bold': item.customThresholds }"
                                                            class="mr-4"
                                                        >
                                                            {{ item.temperature?.upper.toFixed(1) || '-' }}
                                                        </span>
                                                        <v-icon color="red-darken-3">mdi-chevron-down</v-icon>
                                                        <span :class="{ 'font-weight-bold': item.customThresholds }">
                                                            {{ item.temperature?.lower.toFixed(1) || '-' }}
                                                        </span>
                                                    </div>
                                                </template>

                                                <!-- Type column -->
                                                <template #item.type="{ item }">
                                                    <v-chip
                                                        :color="item.customThresholds ? 'warning' : 'secondary'"
                                                        variant="elevated"
                                                        class="text-button font-weight-medium"
                                                    >
                                                        {{ item.customThresholds ? 'CUSTOM' : 'DEFAULT' }}
                                                    </v-chip>
                                                </template>

                                                <template #item.action="{ item }">
                                                    <div class="d-flex ga-2">

                                                        <!-- EDIT BUTTON-->
                                                        <v-tooltip text="Edit">
                                                            <template v-slot:activator="{ props }">
                                                                <v-btn
                                                                    v-bind="props"
                                                                    icon
                                                                    size="small"
                                                                    variant="text"
                                                                    color="primary"
                                                                    @click.stop="editThresholdsDialog.open(item)"
                                                                >
                                                                    <v-icon size="20">mdi-pencil</v-icon>
                                                                </v-btn>
                                                            </template>
                                                        </v-tooltip>

                                                        <!-- RESET BUTTON-->
                                                        <v-tooltip text="Reset">
                                                            <template v-slot:activator="{ props }">
                                                                <v-btn
                                                                    v-bind="props"
                                                                    icon
                                                                    size="small"
                                                                    variant="text"
                                                                    color="error"
                                                                    @click.stop="openResetDialog(item)"
                                                                    :disabled="!item.customThresholds"
                                                                >
                                                                    <v-icon size="20">mdi-rotate-left</v-icon>
                                                                </v-btn>
                                                            </template>
                                                        </v-tooltip>

                                                    </div>
                                                </template>
                                            </v-data-table>

                                            <!-- Reset Confirm Dialog -->
                                            <v-dialog
                                                v-model="resetDialog"
                                                max-width="400"
                                            >
                                                <v-card
                                                    prepend-icon="mdi-alert"
                                                    title="Confirm reset"
                                                    text="Are you sure you want to reset to default?"
                                                >
                                                    <v-divider></v-divider>
                                                    <v-card-actions class="justify-center">
                                                        <v-btn @click="resetDialog = false">
                                                            CANCEL
                                                        </v-btn>
                                                        <v-btn
                                                            color="error"
                                                            @click="confirmReset"
                                                        >
                                                            RESET
                                                        </v-btn>
                                                    </v-card-actions>
                                                </v-card>
                                            </v-dialog>
                                        </v-sheet>
                                    </v-card>
                                </v-col>
                            </v-row>
                        </v-container>
                    </div>
                </div>
            </v-main>
        </v-layout>
    </v-container>
    <EditThresholdsDialog ref="editThresholdsDialog" />
</template>

<script setup>
    import Sidebar from '@/components/Sidebar.vue';
    import { usePatientStore } from '@/stores/patientStore'
    import { useThresholdStore } from '@/stores/thresholdStore'
    import { ref, watch, computed } from 'vue'
    import EditThresholdsDialog from '@/components/EditThresholdsDialog.vue'
    import { onMounted } from 'vue'
    import { useTheme } from 'vuetify'
    import { useNotificationStore } from '@/stores/notificationStore'

    const notificationStore = useNotificationStore()
    const editThresholdsDialog = ref(null)
    const thresholdStore = useThresholdStore()
    const patientStore = usePatientStore()
    const resetDialog = ref(false)
    const selectedPatient = ref(null)
    const search = ref('')
    const isSaving = ref(false);
    const { defaults: storeDefaults } = storeToRefs(thresholdStore);
    const theme = useTheme()
    const isDark = computed(() => theme.global.name.value === 'dark')

    const headers = [
        { title: 'Patient', key: 'firstname', align: 'start' },
        { title: '', key: 'lastname', sortable: false, width: '0px' },
        { title: 'Date of Birth', key: 'dateOfBirth', value: item => formatDate(item.dateOfBirth) },
        { title: 'Admission Date', key: 'admissionDate', value: item => formatDate(item.admissionDate) },
        { title: 'Pulse', key: 'pulse', sortable: false },
        { title: 'Oxygen', key: 'oxygen', sortable: false },
        { title: 'Temperature', key: 'temperature', sortable: false },
        { title: 'Type', key: 'type', value: item => item.customThresholds ? 'CUSTOM' : 'DEFAULT' },
        { title: 'Action', key: 'action', sortable: false },
    ]

    function getAvatarColor(name) {
        const colors = ['primary', 'primary', 'success', 'info', 'warning', 'error']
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

    const buttonColor = computed(() =>
        isDark.value ? 'grey-darken-3' : 'grey-lighten-2'
    )
    const saveButtonColor = computed(() =>
        isDark.value ? '#226361' : 'secondary'
    )

    const localDefaults = ref({
        pulse: { lower: 0, upper: 0 },
        oximetry: { lower: 0, upper: 0 },
        temperature: { lower: 0, upper: 0 },
    });

    const initializeLocalDefaults = () => {
        localDefaults.value = {
            pulse: { ...storeDefaults.value.pulse },
            oximetry: { ...storeDefaults.value.oximetry },
            temperature: { ...storeDefaults.value.temperature }
        };
    };

    const openEditDialog = (event, { item }) => {
        editThresholdsDialog.value.open(item);
    };

    const openResetDialog = (patient) => {
        selectedPatient.value = patient
        resetDialog.value = true
    }

    const confirmReset = async () => {
        try {
            if (selectedPatient.value) {
                const patientName = `${selectedPatient.value.firstname} ${selectedPatient.value.lastname}`
                await patientStore.resetThresholds(selectedPatient.value.id);
                notificationStore.showSnackbar(`Thresholds reset for "${patientName}"`, 'success')
            }
        } catch (error) {
            console.error("Failed to reset patient thresholds", error)
            notificationStore.showSnackbar('Failed to reset patient thresholds', 'error')
        } finally {
            resetDialog.value = false;
        }
    };

    const saveDefaultThresholds = async () => {
        isSaving.value = true;
        try {
            await thresholdStore.updateDefaultThresholds(localDefaults.value)
            notificationStore.showSnackbar('Default thresholds saved successfully', 'success')
        } catch (error) {
            console.error("Failed to save default thresholds", error)
            notificationStore.showSnackbar('Failed to save default thresholds', 'error')
        } finally {
            isSaving.value = false;
        }
    };

    const resetLocalChanges = () => {
        try {
            initializeLocalDefaults();
            notificationStore.showSnackbar('Threshold changes undone', 'info');
        } catch (error) {
            console.error("Failed to undo changes", error)
            notificationStore.showSnackbar('Failed to undo changes', 'error');
        }
    };

    async function refreshPatients() {
        try {
            await patientStore.fetchPatients();
            notificationStore.showSnackbar('Patient list has been refreshed', 'success');
        } catch (error) {
            console.error('Error refreshing patients list', error)
            notificationStore.showSnackbar('Error refreshing patient list', 'error');
        }
    }

    onMounted(async () => {
        try {
            await thresholdStore.fetchDefaults();
            initializeLocalDefaults();
            await patientStore.fetchPatients();
        } catch (error) {
            notificationStore.showSnackbar('Error fetching patients and/or thresholds', 'error');
        }
    })

    watch(storeDefaults, (newVal) => {
        if (newVal) {
            initializeLocalDefaults();
        }
    }, { immediate: true });

</script>

<style scoped>
    :deep(.v-data-table-header__content) {
        justify-content: center !important;
    }

    :deep(.centered-input .v-input__control input) {
        text-align: center !important;
    }

    .non-interactive-field :deep(.v-input__control) {
        pointer-events: none;
        cursor: default;
    }

    .non-interactive-field :deep(input) {
        caret-color: transparent;
        user-select: none;
    }

    .custom-data-table :deep(tr > td:first-child) {
        padding-left: 30px !important;
    }

    .custom-data-table :deep(tr > th:first-child) {
        padding-left: 30px !important;
    }

    .custom-data-table :deep(thead > tr > th:nth-child(5)) {
        padding-left: 0px !important;
    }

    .custom-data-table :deep(thead > tr > th:nth-child(6)) {
        padding-left: 30px !important;
    }

    .custom-data-table :deep(thead > tr > th:nth-child(7)) {
        padding-left: 20px !important;
    }

    :deep(.v-data-table__tbody .v-data-table__tr) {
        cursor: pointer;
    }

</style>