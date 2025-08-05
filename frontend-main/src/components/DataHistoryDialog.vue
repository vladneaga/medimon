<template>
    <v-dialog
        v-model="historyDialog"
        max-width="1400"
        min-width="1000"
    >
        <v-card>
            <v-card-title class="d-flex align-center">
                <v-icon
                    icon="mdi-chart-line"
                    class="mr-2"
                ></v-icon>
                Patient Data History
            </v-card-title>

            <v-card-text>
                <!-- patient info header -->
                <v-row class="mb-4">
                    <v-col cols="4">
                        <v-text-field
                            label="Firstname"
                            v-model="selectedPatient.firstname"
                            variant="outlined"
                            readonly
                            density="compact"
                            class="non-interactive-field"
                        ></v-text-field>
                    </v-col>
                    <v-col cols="4">
                        <v-text-field
                            label="Lastname"
                            v-model="selectedPatient.lastname"
                            variant="outlined"
                            readonly
                            density="compact"
                            class="non-interactive-field"
                        ></v-text-field>
                    </v-col>
                    <v-col cols="4">
                        <v-text-field
                            label="Date of Birth"
                            v-model="selectedPatient.dateOfBirth"
                            variant="outlined"
                            readonly
                            density="compact"
                            class="non-interactive-field"
                        ></v-text-field>
                    </v-col>
                </v-row>

                <v-divider class="mb-4"></v-divider>

                <!-- Filter -->
                <v-row class="mb-4">
                    <v-col cols="3">
                        <v-select
                            v-model="timeRange"
                            :items="timeRangeOptions"
                            label="Time Range"
                            variant="outlined"
                            density="compact"
                            @update:modelValue="loadChartData"
                        ></v-select>
                    </v-col>
                
                    <v-col cols="9" class="d-flex align-center justify-end">
                        <v-btn
                            @click="loadChartData"
                            variant="outlined"
                            prepend-icon="mdi-refresh"
                            class="mr-2"
                            :loading="loading"
                        >
                            Refresh
                        </v-btn>
                    </v-col>
                </v-row>

                <!-- Chars -->
                <v-row v-if="!loading">
                    <!-- Pulse Chart -->
                    <v-col cols="12" class="mb-4">
                        <v-card variant="outlined">
                            <v-card-title class="text-h6 d-flex align-center">
                                <v-icon icon="mdi-heart-pulse" class="mr-2 text-red"></v-icon>
                                Pulse History (bpm)
                            </v-card-title>
                            <v-card-text>
                                <div style="height: 300px;">
                                    <Line
                                        :data="pulseChartData"
                                        :options="getPulseChartOptions()"
                                    />
                                </div>
                            </v-card-text>
                        </v-card>
                    </v-col>

                    <!-- Oximetry Chart -->
                    <v-col cols="12" class="mb-4">
                        <v-card variant="outlined">
                            <v-card-title class="text-h6 d-flex align-center">
                                <v-icon icon="mdi-water-percent" class="mr-2 text-blue"></v-icon>
                                Oximetry History (%)
                            </v-card-title>
                            <v-card-text>
                                <div style="height: 300px;">
                                    <Line
                                        :data="oximetryChartData"
                                        :options="getOximetryChartOptions()"
                                    />
                                </div>
                            </v-card-text>
                        </v-card>
                    </v-col>

                    <!-- Temperature Chart -->
                    <v-col cols="12" class="mb-4">
                        <v-card variant="outlined">
                            <v-card-title class="text-h6 d-flex align-center">
                                <v-icon icon="mdi-thermometer" class="mr-2 text-orange"></v-icon>
                                Temperature History (°C)
                            </v-card-title>
                            <v-card-text>
                                <div style="height: 300px;">
                                    <Line
                                        :data="temperatureChartData"
                                        :options="getTemperatureChartOptions()"
                                    />
                                </div>
                            </v-card-text>
                        </v-card>
                    </v-col>
                </v-row>

                <!-- cool loading screen -->
                <v-row v-if="loading" class="fill-height">
                    <v-col cols="12" class="text-center">
                        <v-progress-circular
                            indeterminate
                            size="64"
                            color="primary"
                        ></v-progress-circular>
                        <div class="mt-4 text-h6">Loading chart data...</div>
                    </v-col>
                </v-row>

                <!-- Summarry -->
                <v-row class="mt-4" v-if="!loading">
                    <v-col cols="12">
                        <v-card variant="outlined" color="black">
                            <v-card-title class="text-h6">Period Statistics</v-card-title>
                            <v-card-text>
                                <v-row>
                                    <v-col cols="4">
                                        <div class="text-center">
                                            <div class="text-h5 text-red">{{ stats.pulse.avg }} bpm</div>
                                            <div class="text-body-2">Avg Pulse</div>
                                            <div class="text-caption">Min: {{ stats.pulse.min }} | Max: {{ stats.pulse.max }}</div>
                                        </div>
                                    </v-col>
                                    <v-col cols="4">
                                        <div class="text-center">
                                            <div class="text-h5 text-blue">{{ stats.oximetry.avg }}%</div>
                                            <div class="text-body-2">Avg Oximetry</div>
                                            <div class="text-caption">Min: {{ stats.oximetry.min }} | Max: {{ stats.oximetry.max }}</div>
                                        </div>
                                    </v-col>
                                    <v-col cols="4">
                                        <div class="text-center">
                                            <div class="text-h5 text-orange">{{ stats.temperature.avg }}°C</div>
                                            <div class="text-body-2">Avg Temperature</div>
                                            <div class="text-caption">Min: {{ stats.temperature.min }} | Max: {{ stats.temperature.max }}</div>
                                        </div>
                                    </v-col>
                                </v-row>
                                <v-row class="mt-2">
                                    <v-col cols="12" class="text-center">
                                        <v-chip
                                            :color="stats.alerts > 0 ? 'error' : stats.warnings > 0 ? 'warning' : 'success'"
                                            variant="flat"
                                        >
                                            {{ stats.dataPoints }} readings | {{ stats.warnings }} warnings | {{ stats.alerts }} alerts
                                        </v-chip>
                                    </v-col>
                                </v-row>
                            </v-card-text>
                        </v-card>
                    </v-col>
                </v-row>
            </v-card-text>

            <v-divider></v-divider>

            <v-card-actions>
                <v-spacer></v-spacer>
                <v-btn
                    color="primary"
                    variant="text"
                    @click="historyDialog = false"
                >
                    Close
                </v-btn>
            </v-card-actions>
        </v-card>
    </v-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler
} from 'chart.js'
import { Line } from 'vue-chartjs'
import { usePatientStore } from '@/stores/patientStore'
import { useThresholdStore } from '@/stores/thresholdStore'
import { reactive } from 'vue'

// registering Chart.js 
ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler
)

const patientStore = usePatientStore()
const thresholdStore = useThresholdStore()

const historyDialog = ref(false)
const loading = ref(false)
const selectedPatient = ref({
    id: null,
    firstname: '',
    lastname: '',
    dateOfBirth: '',
    pulse: { upper: 100, lower: 60 },
    oximetry: { upper: 100, lower: 95 },
    temperature: { upper: 38, lower: 36 }

})

const historyData = ref([])
const timeRange = ref('24h')
const chartType = ref('individual')

// filter options
const timeRangeOptions = [
    { title: 'Last 24 Hours', value: '24h' },
    { title: 'Last 3 Days', value: '3d' },
    { title: 'Last 7 Days', value: '7d' },
    { title: 'Last 30 Days', value: '30d' }
]

// Chart Data for Charts.js
const pulseChartData = computed(() => ({
    labels: historyData.value.map(item => formatTime(item.timestamp)),
    datasets: [
        {
            label: 'Pulse',
            data: historyData.value.map(item => item.pulse),
            borderColor: '#f44336',
            backgroundColor: 'rgba(244, 67, 54, 0.1)',
            fill: true,
            tension: 0.4,
            pointRadius: 3,
            pointHoverRadius: 5
        },
        {
            label: 'Upper Threshold',
            data: historyData.value.map(() => selectedPatient.value.pulse.upper),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        },
        {
            label: 'Lower Threshold',
            data: historyData.value.map(() => selectedPatient.value.pulse.lower),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        }
    ]
}))

const oximetryChartData = computed(() => ({
    labels: historyData.value.map(item => formatTime(item.timestamp)),
    datasets: [
        {
            label: 'Oximetry',
            data: historyData.value.map(item => item.oximetry),
            borderColor: '#2196f3',
            backgroundColor: 'rgba(33, 150, 243, 0.1)',
            fill: true,
            tension: 0.4,
            pointRadius: 3,
            pointHoverRadius: 5
        },
        {
            label: 'Upper Threshold',
            data: historyData.value.map(() => selectedPatient.value.oximetry.upper),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        },
        {
            label: 'Lower Threshold',
            data: historyData.value.map(() => selectedPatient.value.oximetry.lower),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        }
    ]
}))

const temperatureChartData = computed(() => ({
    labels: historyData.value.map(item => formatTime(item.timestamp)),
    datasets: [
        {
            label: 'Temperature',
            data: historyData.value.map(item => item.temperature),
            borderColor: '#ff5722',
            backgroundColor: 'rgba(255, 87, 34, 0.1)',
            fill: true,
            tension: 0.4,
            pointRadius: 3,
            pointHoverRadius: 5
        },
        {
            label: 'Upper Threshold',
            data: historyData.value.map(() => selectedPatient.value.temperature.upper),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        },
        {
            label: 'Lower Threshold',
            data: historyData.value.map(() => selectedPatient.value.temperature.lower),
            borderColor: '#ff9800',
            backgroundColor: 'transparent',
            borderDash: [5, 5],
            pointRadius: 0,
            fill: false
        }
    ]
}))

const combinedChartData = computed(() => ({
    labels: historyData.value.map(item => formatTime(item.timestamp)),
    datasets: [
        {
            label: 'Pulse (normalized)',
            data: historyData.value.map(item => normalizeValue(item.pulse, 60, 100)),
            borderColor: '#f44336',
            backgroundColor: 'transparent',
            tension: 0.4,
            pointRadius: 3,
            fill: false
        },
        {
            label: 'Oximetry (normalized)',
            data: historyData.value.map(item => normalizeValue(item.oximetry, 95, 100)),
            borderColor: '#2196f3',
            backgroundColor: 'transparent',
            tension: 0.4,
            pointRadius: 3,
            fill: false
        },
        {
            label: 'Temperature (normalized)',
            data: historyData.value.map(item => normalizeValue(item.temperature, 36, 38)),
            borderColor: '#ff5722',
            backgroundColor: 'transparent',
            tension: 0.4,
            pointRadius: 3,
            fill: false
        }
    ]
}))

// Statistics
const stats = computed(() => {
    if (historyData.value.length === 0) {
        return {
            pulse: { avg: 0, min: 0, max: 0 },
            oximetry: { avg: 0, min: 0, max: 0 },
            temperature: { avg: 0, min: 0, max: 0 },
            dataPoints: 0,
            warnings: 0,
            alerts: 0
        }
    }

    const pulseValues = historyData.value.map(d => d.pulse)
    const oximetryValues = historyData.value.map(d => d.oximetry)
    const temperatureValues = historyData.value.map(d => d.temperature)

    let warnings = 0
    let alerts = 0

    historyData.value.forEach(item => {
        const status = getOverallStatus(item.pulse, item.oximetry, item.temperature)
        if (status === 'warning') warnings++
        if (status === 'critical') alerts++
    })

    return {
        pulse: {
            avg: Math.round(pulseValues.reduce((a, b) => a + b, 0) / pulseValues.length),
            min: Math.min(...pulseValues),
            max: Math.max(...pulseValues)
        },
        oximetry: {
            avg: (oximetryValues.reduce((a, b) => a + b, 0) / oximetryValues.length).toFixed(1),
            min: Math.min(...oximetryValues).toFixed(1),
            max: Math.max(...oximetryValues).toFixed(1)
        },
        temperature: {
            avg: (temperatureValues.reduce((a, b) => a + b, 0) / temperatureValues.length).toFixed(1),
            min: Math.min(...temperatureValues).toFixed(1),
            max: Math.max(...temperatureValues).toFixed(1)
        },
        dataPoints: historyData.value.length,
        warnings,
        alerts
    }
})

const open = async (patient) => {
    if (!patient) return

    const currentThresholds = patient.customThresholds
        ? patient
        : { ...patient, ...thresholdStore.defaults }

    selectedPatient.value = {
        ...patient,
        pulse: { ...currentThresholds.pulse },
        oximetry: { ...currentThresholds.oximetry },
        temperature: { ...currentThresholds.temperature }
    }

    historyDialog.value = true
    await loadChartData()
}


const loadChartData = async () => {
    loading.value = true
    try {
        await new Promise(resolve => setTimeout(resolve, 1000))
        historyData.value = generateMockChartData()
    } catch (error) {
        console.error('Error loading chart data:', error)
    } finally {
        loading.value = false
    }
}

const generateMockChartData = () => {
    const data = []
    const now = new Date()
    // default is 24 hours/60 minutes
    let intervals = 24
    let stepMinutes = 60

    switch (timeRange.value) {
        case '24h':
            intervals = 24
            stepMinutes = 60
            break
        case '3d':
            intervals = 36
            stepMinutes = 120
            break
        case '7d':
            intervals = 84
            stepMinutes = 120
            break
        case '30d':
            intervals = 60
            stepMinutes = 720
            break
    }

    for (let i = intervals; i >= 0; i--) {
        const timestamp = new Date(now.getTime() - (i * stepMinutes * 60 * 1000))
        
        // mock data generator
        const pulse = Math.floor(Math.random() * 30) + 70 // 70-100 bpm
        const oximetry = parseFloat((Math.random() * 4 + 90).toFixed(1)) // 90-94%
        const temperature = parseFloat((Math.random() * 1.5 + 36.5).toFixed(1)) // 36.5-38°C

        data.push({
            timestamp: timestamp.toISOString(),
            pulse,
            oximetry,
            temperature
        })
    }

    return data
}

const formatTime = (timestamp) => {
    const date = new Date(timestamp)
    if (timeRange.value === '24h' || timeRange.value === '3d') {
        return date.toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' })
    }
    return date.toLocaleDateString('de-DE', { month: '2-digit', day: '2-digit' })
}

const normalizeValue = (value, min, max) => {
    return ((value - min) / (max - min)) * 100
}

const getOverallStatus = (pulse, oximetry, temperature) => {
    const thresholds = selectedPatient.value
    
    const pulseStatus = getParameterStatus(pulse, thresholds.pulse)
    const oximetryStatus = getParameterStatus(oximetry, thresholds.oximetry)
    const temperatureStatus = getParameterStatus(temperature, thresholds.temperature)
    
    if (pulseStatus === 'critical' || oximetryStatus === 'critical' || temperatureStatus === 'critical') {
        return 'critical'
    }
    if (pulseStatus === 'warning' || oximetryStatus === 'warning' || temperatureStatus === 'warning') {
        return 'warning'
    }
    return 'normal'
}

const getParameterStatus = (value, threshold) => {
    if (value > threshold.upper || value < threshold.lower) {
        return 'critical'
    }
    const warningRange = (threshold.upper - threshold.lower) * 0.1
    if (value > (threshold.upper - warningRange) || value < (threshold.lower + warningRange)) {
        return 'warning'
    }
    return 'normal'
}

// options from Charts.js
const getPulseChartOptions = () => ({
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
        mode: 'index',
        intersect: false,
    },
    scales: {
        y: {
            beginAtZero: false,
            min: 50,
            max: 120,
            title: {
                display: true,
                text: 'BPM'
            }
        },
        x: {
            title: {
                display: true,
                text: 'Time'
            }
        }
    },
    plugins: {
        legend: {
            display: true
        },
        tooltip: {
            mode: 'index',
            intersect: false
        }
    }
})

const getOximetryChartOptions = () => ({
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
        mode: 'index',
        intersect: false,
    },
    scales: {
        y: {
            beginAtZero: false,
            min: 85,
            max: 100,
            title: {
                display: true,
                text: '%'
            }
        },
        x: {
            title: {
                display: true,
                text: 'Time'
            }
        }
    },
    plugins: {
        legend: {
            display: true
        },
        tooltip: {
            mode: 'index',
            intersect: false
        }
    }
})

const getTemperatureChartOptions = () => ({
    responsive: true,
    maintainAspectRatio: false,
    interaction: {
        mode: 'index',
        intersect: false,
    },
    scales: {
        y: {
            beginAtZero: false,
            min: 35,
            max: 40,
            title: {
                display: true,
                text: '°C'
            }
        },
        x: {
            title: {
                display: true,
                text: 'Time'
            }
        }
    },
    plugins: {
        legend: {
            display: true
        },
        tooltip: {
            mode: 'index',
            intersect: false
        }
    }
})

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