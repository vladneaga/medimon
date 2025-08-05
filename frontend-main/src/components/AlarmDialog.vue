<template>
    <v-dialog
        v-model="isOpen"
        persistent
        max-width="600"
    >
        <v-card>
            <v-toolbar color="red-darken-4">
                <v-toolbar-title>
                    <v-icon
                        icon="mdi-alert"
                        class="mr-2"
                    ></v-icon>
                    Critical Alarm!
                </v-toolbar-title>
            </v-toolbar>

            <v-card-text class="pa-4 ">
                <v-alert
                    v-for="alarm in activeAlarms"
                    :key="alarm.id"
                    type="error"
                    class="mb-4 alarm-border"
                    variant="tonal"
                    :icon="getParameterIcon(alarm.parameter)"
                >
                    <div class="d-flex justify-space-between align-center ">
                        <div>
                            <div class="text-h6 font-weight-black">
                                {{ alarm.patientName }}
                            </div>
                            <strong class="text-h6 text-red font-weight-black">{{ getParameterName(alarm.parameter)
                                }}</strong>
                            <div class="text-subtitle-1 font-weight-bold text-red">
                                Value: {{ alarm.value }}
                                <v-icon
                                    v-if="getArrowIcon(alarm.value, alarm.threshold.lower, alarm.threshold.upper)"
                                    :icon="getArrowIcon(alarm.value, alarm.threshold.lower, alarm.threshold.upper)"
                                    size="21"
                                    class="mb-1"
                                ></v-icon>
                                (Threshold: {{ alarm.threshold.lower }} - {{ alarm.threshold.upper }})
                            </div>
                            <div class="text-subtitle-2 text-medium-emphasis">
                                {{ formatDateTime(alarm.timestamp) }}
                            </div>
                        </div>
                        <v-btn
                            variant="outlined"
                            @click="acknowledgeAlarm(alarm.id)"
                        >
                            Acknowledge
                        </v-btn>
                    </div>
                </v-alert>
            </v-card-text>

            <v-card-actions class="pa-4 justify-center">
                <v-btn
                    color="grey"
                    variant="text"
                    @click="closeDialog"
                    class="mr-9"
                >
                    Close
                </v-btn>
                <v-btn
                    color="red-darken-4"
                    variant="elevated"
                    @click="acknowledgeAll"
                >
                    Acknowledge All
                </v-btn>
            </v-card-actions>
        </v-card>
    </v-dialog>
</template>

<script setup>
    import { computed } from 'vue'
    import { useAlarmStore } from '@/stores/alarmStore'

    const alarmStore = useAlarmStore()

    const isOpen = computed(() => alarmStore.dialogOpen)
    const activeAlarms = computed(() => alarmStore.activeAlarms)

    const getParameterName = (parameter) => {
        const names = {
            PULSE: 'Pulse',
            OXIMETRY: 'Oximetry',
            TEMPERATURE: 'Temperature'
        }
        return names[parameter] || parameter
    }

    const getArrowIcon = (value, lowerThreshold, upperThreshold) => {
        if (value < lowerThreshold) {
            return 'mdi-arrow-down-thick';
        } else if (value > upperThreshold) {
            return 'mdi-arrow-up-thick';
        }
        return ''; 
    };
    
    const getParameterIcon = (parameter) => {
        const icons = {
            PULSE: 'mdi-heart-pulse',
            OXIMETRY: 'mdi-water-percent',
            TEMPERATURE: 'mdi-thermometer'
        }
        return icons[parameter] || 'mdi-alert'
    }

    const formatDateTime = (date) => {
        return new Date(date).toLocaleString()
    }

    const acknowledgeAlarm = (alarmId) => {
        alarmStore.acknowledgeAlarm(alarmId)
    }

    const acknowledgeAll = () => {
        alarmStore.acknowledgeAllAlarms()
    }

    const closeDialog = () => {
        alarmStore.closeDialog()
    }
</script>

<style>
    .alarm-border {
        outline: px solid red !important;
        outline-offset: -2px;
        animation: pulse 2s infinite;
        position: relative;
    }

    @keyframes pulse {
        0% {
            box-shadow: 0 0 0 0 rgba(255, 0, 0, 0.7);
        }

        70% {
            box-shadow: 0 0 0 10px rgba(255, 0, 0, 0);
        }

        100% {
            box-shadow: 0 0 0 0 rgba(255, 0, 0, 0);
        }
    }
</style>