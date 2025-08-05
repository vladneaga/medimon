import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import axios from 'axios'
import { usePatientStore } from './patientStore'

const PHYSICIAN_API = 'http://localhost:8082/physicians'


export const useThresholdStore = defineStore('thresholds', () => {

    const defaults = ref({
        pulse: { lower: 0, upper: 0 }, 
        oximetry: { lower: 0, upper: 0 },
        temperature: { lower: 0, upper: 0 }
    });

    const fetchDefaults = async () => {
        try {
            const [pulse, oximetry, temp] = await Promise.all([
                axios.get(`${PHYSICIAN_API}/defaultThreshold/PULSE`),
                axios.get(`${PHYSICIAN_API}/defaultThreshold/OXIMETRY`),
                axios.get(`${PHYSICIAN_API}/defaultThreshold/TEMPERATURE`)
            ])

            defaults.value = {
                pulse: {
                    upper: pulse.data.maxValue,
                    lower: pulse.data.minValue
                },
                oximetry: {
                    upper: oximetry.data.maxValue,
                    lower: oximetry.data.minValue
                },
                temperature: {
                    upper: temp.data.maxValue,
                    lower: temp.data.minValue
                }
            }
        } catch (error) {
            console.error("ThresholdStore error fetching defaults", error)
        }
    }

    const updateDefaultThresholds = async (newDefaults) => {
        try {
            await Promise.all([
                axios.patch(`${PHYSICIAN_API}/defaultThreshold/PULSE`, {
                    minValue: newDefaults.pulse.lower,
                    maxValue: newDefaults.pulse.upper
                }),
                axios.patch(`${PHYSICIAN_API}/defaultThreshold/OXIMETRY`, {
                    minValue: newDefaults.oximetry.lower,
                    maxValue: newDefaults.oximetry.upper
                }),
                axios.patch(`${PHYSICIAN_API}/defaultThreshold/TEMPERATURE`, {
                    minValue: newDefaults.temperature.lower,
                    maxValue: newDefaults.temperature.upper
                })
            ]);

            await fetchDefaults(); 
            
            try {
                const patientStore = usePatientStore();
                await patientStore.fetchPatients();
            } catch (patientError) {
                console.error("Patient reload error:", patientError);
            }
            
        } catch (error) {
            console.error("ThresholdStore error updating default thresholds:", error);
            throw error; 
        } 
    };

    return {
        defaults,
        fetchDefaults,
        updateDefaultThresholds
    }
})