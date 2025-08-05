import { defineStore } from 'pinia'
import { ref } from 'vue'
import { usePatientStore } from './patientStore'
import { useNotificationStore } from './notificationStore'

export const useAlarmStore = defineStore('alarm', () => {
    const activeAlarms = ref([])
    const acknowledgedAlarms = ref([])
    const dialogOpen = ref(false)
    const alarmsEnabled = ref(true)
    const notificationStore = useNotificationStore();

    const toggleAlarms = () => {
        alarmsEnabled.value = !alarmsEnabled.value
        if (!alarmsEnabled.value) {
            acknowledgeAllAlarms()
        }
    }

    const triggerAlarm = (patientId, patientName, parameter, value, threshold) => {
        if (!alarmsEnabled.value) {
            notificationStore.showSnackbar('Alarms are disabled', 'error');
            return
        }
        const existingAlarm = activeAlarms.value.find(
            a => a.patientId === patientId &&
                a.parameter === parameter &&
                !a.acknowledged
        );

        if (existingAlarm) {
            existingAlarm.value = value;
            existingAlarm.timestamp = new Date().toISOString();
            return;
        }

        const alarm = {
            id: `${Date.now()}-${parameter}`,
            patientId,
            patientName,
            parameter,
            value,
            threshold,
            timestamp: new Date().toISOString(),
            acknowledged: false
        };

        activeAlarms.value.push(alarm);
        if (!dialogOpen.value) {
            dialogOpen.value = true;
        }
    }

    function acknowledgeAlarm(alarmId) {
        const alarmIndex = activeAlarms.value.findIndex(a => a.id === alarmId)
        if (alarmIndex !== -1) {
            const [alarm] = activeAlarms.value.splice(alarmIndex, 1)
            acknowledgedAlarms.value.push(alarm)

            if (activeAlarms.value.length === 0) {
                dialogOpen.value = false
            }
        }
    }

    function acknowledgeAllAlarms() {
        acknowledgedAlarms.value.push(...activeAlarms.value)
        activeAlarms.value = []
        dialogOpen.value = false
    }

    function closeDialog() {
        dialogOpen.value = false
    }

    function openDialog() {
        dialogOpen.value = true
    }

    function hasActiveAlarm(patientId, parameter) {
        return activeAlarms.value.some(
            a => a.patientId === patientId && a.parameter === parameter
        )
    }

    function clearPatientAlarms(patientId) {
        activeAlarms.value = activeAlarms.value.filter(
            a => a.patientId !== patientId
        );
    }

    function clearParameterAlarm(patientId, parameter) {
        activeAlarms.value = activeAlarms.value.filter(
            a => !(a.patientId === patientId && a.parameter === parameter)
        );
    }

    const triggerTestAlarm = () => {
        const patientStore = usePatientStore();

        if (!patientStore.selectedPatient) {
            notificationStore.showSnackbar('No patient selected', 'error');
            return;
        }

        const patientId = patientStore.selectedPatient.id;
        const patientName = `${patientStore.selectedPatient.firstname} ${patientStore.selectedPatient.lastname}`;

        const pulseTestValue = patientStore.selectedPatient.pulse.upper + 10;
        const oximetryTestValue = patientStore.selectedPatient.oximetry.lower - 5;
        const temperatureTestValue = patientStore.selectedPatient.temperature.upper + 1;

        triggerAlarm(
            patientId,
            patientName,
            'PULSE',
            pulseTestValue,
            patientStore.selectedPatient.pulse
        );

        triggerAlarm(
            patientId,
            patientName,
            'OXIMETRY',
            oximetryTestValue,
            patientStore.selectedPatient.oximetry
        );

        triggerAlarm(
            patientId,
            patientName,
            'TEMPERATURE',
            temperatureTestValue,
            patientStore.selectedPatient.temperature
        );
    }

    return {
        activeAlarms,
        acknowledgedAlarms,
        dialogOpen,
        alarmsEnabled,
        triggerAlarm,
        acknowledgeAlarm,
        acknowledgeAllAlarms,
        hasActiveAlarm,
        closeDialog,
        openDialog,
        clearPatientAlarms,
        clearParameterAlarm,
        triggerTestAlarm,
        toggleAlarms
    }
})