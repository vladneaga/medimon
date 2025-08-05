import { defineStore } from 'pinia'
import { ref, watch, computed } from 'vue'
import axios from 'axios'
import { useThresholdStore } from './thresholdStore'
import { useClientStore } from './clientStore'

const PATIENT_API = 'http://localhost:8082/patients'
const PHYSICIAN_API = 'http://localhost:8082/physicians'
const DEVICE_API = 'http://localhost:8082/devices'

export const usePatientStore = defineStore('patient', () => {
    const patients = ref([])
    const selectedPatient = ref(null)
    const loading = ref(false)
    const error = ref(null)
    const thresholdStore = useThresholdStore()
    const clientStore = useClientStore()

    const fetchPatients = async () => {
        loading.value = true
        try {
            const response = await axios.get(PATIENT_API)
            patients.value = response.data.map(processPatient)
            
            error.value = null
        } catch (err) {
            console.error("PatientStore error fetching patients", err)
            throw err
        } finally {
            loading.value = false
        }
    }

    const addPatient = async (patientData) => {
        try {
            const response = await axios.post(PATIENT_API, patientData, {
                headers: {
                    'Content-Type': 'application/json'
                }
            });
            let addedPatient = processPatient(response.data);

            const assignedClientId = patientData.assignedClient;

            if (assignedClientId) {
                try {
                    await axios.patch(`${DEVICE_API}/${assignedClientId}/assign/${addedPatient.id}`);
                    const client = clientStore.clients.find(c => c.id === assignedClientId);
                    addedPatient = {
                        ...addedPatient,
                        deviceId: assignedClientId,
                        assignedClient: client ? client.username : `ID: ${assignedClientId}`
                    };
                } catch (err) {
                    console.error("PatientStore error assigning device/client during patient creation", err);
                }
            }
            patients.value.push(addedPatient);
            return addedPatient;
        } catch (err) {
            console.error("PatientStore error adding patient", err)
            throw err
        }
    }

    const updatePatient = async (id, updateData) => {
        try {
            const patientPayload = { ...updateData };
            const assignedClientId = patientPayload.assignedClient;
            delete patientPayload.assignedClient;
    
            const response = await axios.patch(
                `${PATIENT_API}/${id}`,
                patientPayload
            );
            let updatedPatient = processPatient(response.data);
    
            if (assignedClientId) {
                try {
                    await axios.patch(`${DEVICE_API}/${assignedClientId}/assign/${id}`);
                    const client = clientStore.clients.find(c => c.id === assignedClientId);
                    if (client) {
                        updatedPatient.assignedClient = client.username;
                        updatedPatient.deviceId = assignedClientId; 
                    } else {
                        updatedPatient.assignedClient = `Device ${assignedClientId}`;
                        updatedPatient.deviceId = assignedClientId;
                    }
                } catch (assignError) {
                    console.error("PatientStore error assigning device/client", assignError);
                }
            } else {
                updatedPatient.deviceId = null;
                updatedPatient.assignedClient = 'Unassigned';
            }
    
            const index = patients.value.findIndex(p => p.id === id);
            if (index !== -1) {
                patients.value[index] = updatedPatient;
            }

            if (selectedPatient.value?.id === id) {
                const oldDeviceId = selectedPatient.value.deviceId;
                selectedPatient.value = { ...updatedPatient };
            }
            
            return updatedPatient;
            
        } catch (err) {
            console.error("PatientStore error updating patient", err);
            throw err;
        }
    }

    const deletePatient = async (id) => {
        try {
            await axios.delete(`${PATIENT_API}/${id}`)
            patients.value = patients.value.filter(p => p.id !== id)

            if (selectedPatient.value?.id === id) {
                selectedPatient.value = null
                localStorage.removeItem('selectedPatientId');
            }
        } catch (error) {
            console.error("PatientStore error deleting patient", error)
            throw error
        }
    }

    const setSelectedPatient = (patient) => {
        selectedPatient.value = patient;
        if (patient) {
            localStorage.setItem('selectedPatientId', patient.id);
        } else {
            localStorage.removeItem('selectedPatientId');
        }
    }

    // there is no need for this anymore as backend finally provides the data
    // FIX LATER if time (lots of refactoring)
    const processPatient = (patient) => {

        const thresholds = patient.thresholds || [];
        const pulse = thresholds.find(t => t.parameterType === 'PULSE');
        const oximetry = thresholds.find(t => t.parameterType === 'OXIMETRY');
        const temperature = thresholds.find(t => t.parameterType === 'TEMPERATURE');

        const {
            pulse: defaultPulse,
            oximetry: defaultOximetry,
            temperature: defaultTemperature
        } = thresholdStore.defaults;
        
        const customThresholds = patient.thresholds.some(threshold => threshold.default === false);

        let assignedClientUsername = 'Unassigned';
        if (patient.deviceId) {
            const client = clientStore.clients.find(c => c.id === patient.deviceId);
            assignedClientUsername = client ? client.username : `Device ${patient.deviceId}`;
        }
        return {
            ...patient,
            pulse: {
                upper: pulse.maxValue ,
                lower: pulse?.minValue || defaultPulse.lower,
            },
            oximetry: {
                upper: oximetry?.maxValue || defaultOximetry.upper,
                lower: oximetry?.minValue || defaultOximetry.lower,
            },
            temperature: {
                upper: temperature?.maxValue || defaultTemperature.upper,
                lower: temperature?.minValue || defaultTemperature.lower,
            },
            customThresholds: customThresholds,
            assignedClient: assignedClientUsername,
            deviceId: patient.deviceId || null,
        }
    }


    const unassignDeviceFromPatient = async (patientId) => {
        try {
            const patient = patients.value.find(p => p.id === patientId);
            if (!patient || !patient.deviceId) {
                throw new Error("No device assigned to this patient.");
            }
            const device = clientStore.clients.find(c => c.id === patient.deviceId);
            if (!device) {
                throw new Error("Device not found.");
            }
            if (device.status && String(device.status).toLowerCase() !== 'inactive') {
                throw new Error("Device can only be unassigned when it is inactive.");
            }
            await axios.patch(`${DEVICE_API}/${patient.deviceId}/unassign`);
            const updatedPatient = {
                ...patient,
                deviceId: null,
                assignedClient: 'Unassigned'
            };
            const index = patients.value.findIndex(p => p.id === patientId);
            if (index !== -1) {
                patients.value[index] = updatedPatient;
            }
            if (selectedPatient.value?.id === patientId) {
                selectedPatient.value = updatedPatient;
            } 
        } catch (err) {
            console.error("PatientStore error unassigning device", err);
            throw err;
        }
    };

    const updateThresholds = async (patientId, thresholds) => {
        try {
            await Promise.all([
                axios.patch(`${PHYSICIAN_API}/${patientId}/threshold/PULSE`, {
                    minValue: thresholds.pulse.lower,
                    maxValue: thresholds.pulse.upper
                }),
                axios.patch(`${PHYSICIAN_API}/${patientId}/threshold/OXIMETRY`, {
                    minValue: thresholds.oximetry.lower,
                    maxValue: thresholds.oximetry.upper
                }),
                axios.patch(`${PHYSICIAN_API}/${patientId}/threshold/TEMPERATURE`, {
                    minValue: thresholds.temperature.lower,
                    maxValue: thresholds.temperature.upper
                })
            ]);

            await fetchPatients();
            if (selectedPatient.value?.id === patientId) {
                const updatedPatient = patients.value.find(p => p.id === patientId);
                Object.assign(selectedPatient.value, updatedPatient);
            }
        } catch (error) {
            console.error("PatientStore error updating thresholds", error)
            throw error
        }
    }

    const resetThresholds = async (patientId) => {
        try {
            await axios.patch(`${PHYSICIAN_API}/${patientId}/thresholds/reset`);
            await fetchPatients();
        } catch (error) {
            console.error("Error in patientStore resetting thresholds", error);
            throw error;
        }
    };

    const assignedCount = computed(() => 
        patients.value.filter(patient => patient.assignedClient && patient.assignedClient !== 'Unassigned').length
    )

    const unassignedCount = computed(() => 
        patients.value.filter(patient => !patient.assignedClient || patient.assignedClient === 'Unassigned').length
    )

    watch(patients, (newPatients) => {
        if (selectedPatient.value) {
            const updatedPatient = newPatients.find(p => p.id === selectedPatient.value.id);
            if (updatedPatient) {
                selectedPatient.value = { ...updatedPatient };
            } else {
                selectedPatient.value = null;
                localStorage.removeItem('selectedPatientId');
            }
        }
    }, { deep: true });

    return {
        patients,
        selectedPatient,
        loading,
        error,
        assignedCount,
        unassignedCount,
        fetchPatients,
        addPatient,
        updatePatient,
        deletePatient,
        setSelectedPatient,
        updateThresholds,
        unassignDeviceFromPatient,
        resetThresholds
    }
})