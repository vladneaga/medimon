<template>
    <v-dialog
        v-model="editDialog"
        max-width="800"
        min-width="580"
    >
        <v-card>
            <v-card-title class="d-flex align-center mb-n4">
                <v-icon
                    icon="mdi-heart-cog"
                    class="mr-2"
                    color="primary"
                ></v-icon>
                Edit Patient Thresholds
            </v-card-title>

            <v-card-text>
                <v-row class="align-center">
                    <v-col cols="5">
                        <v-divider
                            class="border-opacity-50"
                            color=""
                        ></v-divider>
                    </v-col>
                    <v-col
                        cols="2"
                        class="text-center"
                    >
                        <span class="text-h6 ">Patient</span>
                    </v-col>
                    <v-col cols="5">
                        <v-divider
                            class="border-opacity-50"
                            color=""
                        ></v-divider>
                    </v-col>
                </v-row>

                <v-row class=" ml-16 mr-n8 mt-5">

                    <v-col cols="10">
                        <div class="d-flex align-center justify-space-between">
                            <!-- Left: Avatar -->
                            <v-avatar
                                :color="getAvatarColor(editedPatient.firstname)"
                                size="42"
                                class="mr-4"
                            >
                                <span class="text-white font-weight-bold">
                                    {{ getInitials(editedPatient.firstname, editedPatient.lastname) }}
                                </span>
                            </v-avatar>

                            <!-- Right: Patient Data in Columns -->
                            <div class="d-flex flex-grow-1 justify-space-between">
                                <!-- Name Column -->
                                <div class="d-flex flex-column">
                                    <div class="text-subtitle-2 text-medium-emphasis text-primary">Name</div>
                                    <div class="text-body-1 font-weight-bold">
                                        {{ editedPatient.firstname }} {{ editedPatient.lastname }}
                                    </div>
                                </div>

                                <!-- Date of Birth Column -->
                                <div class="d-flex flex-column">
                                    <div class="text-subtitle-2 text-medium-emphasis text-primary">Date of Birth</div>
                                    <div class="d-flex align-center">
                                        <v-icon
                                            size="16"
                                            class="mr-1"
                                            color="medium-emphasis"
                                        >mdi-calendar</v-icon>
                                        <span class="text-body-1 font-weight-medium">
                                            {{ formatDate(editedPatient.dateOfBirth) }}
                                        </span>
                                    </div>
                                </div>

                                <!-- Admission Date Column -->
                                <div class="d-flex flex-column">
                                    <div class="text-subtitle-2 text-medium-emphasis text-primary">Admission Date</div>
                                    <div class="d-flex align-center">
                                        <v-icon
                                            size="16"
                                            class="mr-1"
                                            color="medium-emphasis"
                                        >mdi-calendar-clock</v-icon>
                                        <span class="text-body-1 font-weight-medium">
                                            {{ formatDate(editedPatient.admissionDate) }}
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </v-col>
                </v-row>

                <v-row class="align-center mt-5">
                    <v-col cols="5">
                        <v-divider
                            class="border-opacity-50"
                            color=""
                        ></v-divider>
                    </v-col>
                    <v-col
                        cols="2"
                        class="text-center"
                    >
                        <span class="text-h6 ">Thresholds</span>
                    </v-col>
                    <v-col cols="5">
                        <v-divider
                            class="border-opacity-50"
                            color=""
                        ></v-divider>
                    </v-col>
                </v-row>
                <v-row class="mt-2 mb-n6">
                    <v-col cols="4">
                        <div class="text-h6 text-center">
                            <v-icon
                                icon="mdi-heart-pulse"
                                class="mr-2 text-red"
                            ></v-icon>
                            Pulse [bpm]
                        </div>
                        <v-number-input
                            v-model="editedPatient.pulse.upper"
                            label="Upper"
                            :step="1"
                            class="mt-2"
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                        <v-number-input
                            v-model="editedPatient.pulse.lower"
                            label="Lower"
                            :step="1"
                            class=""
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                    </v-col>

                    <v-col cols="4">
                        <div class="text-h6 text-center">
                            <v-icon
                                icon="mdi-water-percent"
                                class="text-blue"
                            ></v-icon>
                            Oximetry [%]
                        </div>
                        <v-number-input
                            v-model="editedPatient.oximetry.upper"
                            label="Upper"
                            :step="0.1"
                            :precision="1"
                            class="mt-2"
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                        <v-number-input
                            v-model="editedPatient.oximetry.lower"
                            label="Lower"
                            :step="0.1"
                            :precision="1"
                            class=""
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                    </v-col>

                    <v-col cols="4">
                        <div class="text-h6 text-center">
                            <v-icon
                                icon="mdi-thermometer"
                                class=" text-orange"
                            ></v-icon>
                            Temperature [°C]
                        </div>
                        <v-number-input
                            v-model="editedPatient.temperature.upper"
                            label="Upper"
                            :step="0.1"
                            :precision="1"
                            class="mt-2"
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                        <v-number-input
                            v-model="editedPatient.temperature.lower"
                            label="Lower"
                            :step="0.1"
                            :precision="1"
                            class=""
                            density="comfortable"
                            control-variant="split"
                            variant="outlined"
                        ></v-number-input>
                    </v-col>
                </v-row>
            </v-card-text>

            <v-divider></v-divider>

            <v-card-actions class="pa-4 justify-center">
                <v-btn
                    variant="text"
                    @click="editDialog = false"
                    class="mr-2"
                >
                    Cancel
                </v-btn>
                <v-btn
                    variant="flat"
                    @click="saveChanges"
                    color="primary"
                    class="ml-2"
                >
                    UPDATE
                </v-btn>
            </v-card-actions>
        </v-card>
    </v-dialog>
</template>

<script setup>
    import { ref } from 'vue'
    import { usePatientStore } from '@/stores/patientStore'
    import { useThresholdStore } from '@/stores/thresholdStore'
    import { useNotificationStore } from '@/stores/notificationStore'


    const patientStore = usePatientStore()
    const thresholdStore = useThresholdStore()
    const notificationStore = useNotificationStore()

    const editDialog = ref(false)
    const editedPatient = ref({
        id: null,
        firstname: '',
        lastname: '',
        dateOfBirth: '',
        pulse: { upper: 0, lower: 0 },
        oximetry: { upper: 0, lower: 0 },
        temperature: { upper: 0, lower: 0 }
    })

    const open = (patient) => {
        if (!patient) return;

        const currentPatient = patientStore.patients.find(p => p.id === patient.id) || patient;

        const thresholds = {
            pulse: currentPatient.pulse || { ...thresholdStore.defaults.pulse },
            oximetry: currentPatient.oximetry || { ...thresholdStore.defaults.oximetry },
            temperature: currentPatient.temperature || { ...thresholdStore.defaults.temperature }
        };

        editedPatient.value = {
            ...currentPatient,
            pulse: { ...thresholds.pulse },
            oximetry: { ...thresholds.oximetry },
            temperature: { ...thresholds.temperature }
        };

        editDialog.value = true;
    }

    const saveChanges = async () => {
        try {
            const patientName = `${editedPatient.value.firstname} ${editedPatient.value.lastname}`; 
            await patientStore.updateThresholds(editedPatient.value.id, {
                pulse: editedPatient.value.pulse,
                oximetry: editedPatient.value.oximetry,
                temperature: editedPatient.value.temperature
            })
            editDialog.value = false
            notificationStore.showSnackbar(`Saved thresholds for "${patientName}"`, 'success');
        } catch (error) {
            notificationStore.showSnackbar('Error changing thresholds', 'error');

        }
    }
   
    const formatDate = (dateValue) => {
        if (!dateValue) return '';

        const date = new Date(dateValue);
        const day = String(date.getDate()).padStart(2, '0');
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const year = date.getFullYear();
        return `${day}.${month}.${year}`;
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
    
    defineExpose({ open })
</script>

<style scoped>
    .non-interactive-field :deep(.v-input__control) {
        pointer-events: none;
        cursor: default;
    }

    .non-interactive-field :deep(input) {
        caret-color: transparent;
        user-select: none;
    }
</style>