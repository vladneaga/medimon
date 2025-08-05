import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import SockJS from 'sockjs-client/dist/sockjs.min.js'
import { Client } from '@stomp/stompjs'
import { usePatientStore } from './patientStore'
import { useAlarmStore } from './alarmStore'

export const useLiveDataStore = defineStore('liveData', () => {
    const patientStore = usePatientStore()
    const alarmStore = useAlarmStore()

    const pulse = ref(null)
    const oximetry = ref(null)
    const temperature = ref(null)
    const ecgData = ref([]) 

    const stompClient = ref(null)
    const isConnected = ref(false)
    const currentPatientId = ref(null)
    const currentDeviceId = ref(null) 

    const connectWebSocket = () => {
        
        const selectedPatient = patientStore.selectedPatient;
        if (!selectedPatient?.deviceId) {
            disconnectWebSocket();
            return;
        }

        if (currentPatientId.value !== selectedPatient.id || currentDeviceId.value !== selectedPatient.deviceId) {
           
            if (stompClient.value?.connected) {
                disconnectWebSocket();
                resetData();
            }

            currentPatientId.value = selectedPatient.id;
            currentDeviceId.value = selectedPatient.deviceId;
        }

        if (stompClient.value?.connected &&
            currentPatientId.value === selectedPatient.id &&
            currentDeviceId.value === selectedPatient.deviceId) {
            return;
        }

        const socket = new SockJS('http://localhost:8082/data')

        stompClient.value = new Client({
            webSocketFactory: () => socket,
            reconnectDelay: 5000,
            debug: (str) => console.debug(str),

            onConnect: () => {
                isConnected.value = true
                const deviceId = patientStore.selectedPatient.deviceId
                const patientId = patientStore.selectedPatient.id


                stompClient.value.subscribe(
                    `/topic/temperature/${deviceId}`,
                    message => {
                        const data = JSON.parse(message.body)
                        temperature.value = data.value
                        checkAlarm('TEMPERATURE', data.value, patientId)
                    }
                )

                stompClient.value.subscribe(
                    `/topic/spo/${deviceId}`,
                    message => {
                        const data = JSON.parse(message.body)
                        oximetry.value = data.value
                        checkAlarm('OXIMETRY', data.value, patientId)
                    }
                ) 

                stompClient.value.subscribe(
                    `/topic/ecg/${deviceId}`,
                    message => {
                        const data = JSON.parse(message.body);
                        
                        if (Array.isArray(data.ecgValues)) {
                            ecgData.value = data.ecgValues;
                        } else {
                            ecgData.value = [data.value];
                        }
                    }
                );

                stompClient.value.subscribe(
                    `/topic/pulse/${deviceId}`,
                    message => {
                        const data = JSON.parse(message.body)
                        pulse.value = data.value
                        checkAlarm('PULSE', data.value, patientId)
                    }
                )
            },

            onDisconnect: () => {
                console.log('WebSocket disconnected!')
                isConnected.value = false
                resetData();
            },

            onStompError: (frame) => {
                console.error('Broker reported error:', frame.headers.message)
            }
        })

        stompClient.value.activate()
    }

    const disconnectWebSocket = () => {
        if (stompClient.value?.connected) {
            stompClient.value.deactivate()
        }
        stompClient.value = null
        isConnected.value = false
        currentDeviceId.value = null 
    }

    const resetData = () => {
        pulse.value = null
        oximetry.value = null
        temperature.value = null
        ecgData.value = []
    }

    const checkAlarm = (parameter, value, patientId) => {
        const thresholds = patientStore.selectedPatient?.[parameter.toLowerCase()];

        if (!thresholds) return;

        if (value < thresholds.lower || value > thresholds.upper) {
            const patientName = `${patientStore.selectedPatient.firstname} ${patientStore.selectedPatient.lastname}`;
            alarmStore.triggerAlarm(
                patientId,
                patientName,
                parameter,
                value,
                thresholds
            );
        }
    }

    watch(() => {
        const patient = patientStore.selectedPatient;
        return {
            patientId: patient?.id || null,
            deviceId: patient?.deviceId || null,
            patientExists: !!patient
        };
    }, (newState, oldState) => {
     
        if (!newState.patientExists) {
            disconnectWebSocket();
            currentPatientId.value = null;
            currentDeviceId.value = null;
            resetData();
            return;
        }

        const patientChanged = newState.patientId !== oldState?.patientId;
        const deviceChanged = newState.deviceId !== oldState?.deviceId;

        if (patientChanged || deviceChanged) {
            if (stompClient.value?.connected) {
                console.log('Disconnecting existing connection...');
                disconnectWebSocket();
                resetData();
            }

            currentPatientId.value = newState.patientId;
            currentDeviceId.value = newState.deviceId;

            if (newState.deviceId) {
                connectWebSocket();
            } 
        }
    }, {
        immediate: true,
        deep: true,
        flush: 'sync' 
    });

    return {
        pulse,
        oximetry,
        temperature,
        isConnected,
        currentPatientId,
        currentDeviceId, 
        ecgData,
        connectWebSocket,
        disconnectWebSocket,
        resetData
    }
})