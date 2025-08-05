<template>
    <v-container
        class="position-fixed"
        style="top: 20px; left: 20px; z-index: 1000; padding: 0"
    >
        <v-img
            :width="150"
            src="@/assets/MediMonLogo.png"
        />
        <div class="theme-switch-wrapper">
            <v-icon
                icon="mdi-weather-sunny"
                size="small"
                class="mr-2"
            ></v-icon>
            <v-switch
                v-model="isDark"
                hide-details
                inset
                density="compact"
                @click="toggleTheme"
            ></v-switch>
            <v-icon
                icon="mdi-weather-night"
                size="small"
                class="ml-2"
            ></v-icon>
        </div>
    </v-container>

    <v-main
        class="fill-height d-flex align-center justify-center"
        style="padding: 80px 0; overflow-y: 600px;"
    >
        <v-container style="transform: translateY(-20%);">
            <v-row class="d-flex justify-center">
                <v-card
                    variant="flat"
                    class="pa-0 mb-2 bg-transparent"
                >
                    <v-card-text class="d-flex justify-center text-h6 mb-n12">
                        Welcome to
                    </v-card-text>
                    <v-card-text class="d-flex justify-center text-h2 font-weight-bold mb-n7 text-primary">
                        MediMon
                    </v-card-text>
                    <DateTime size="16" />
                </v-card>

                <v-col
                    cols="12"
                    class="d-flex justify-center"
                >
                    <div style="position: relative; width: 400px; max-width: 100%;">
                        <v-card
                            width="400"
                            class="pa-12 pb-8 "
                            elevation="8"
                            rounded="lg"
                            style="position: relative; z-index: 1;"
                            @keyup.enter="handleLogin"
                        >
                            <v-text-field
                                v-model="username"
                                density="compact"
                                :rules="[v => !!v]"
                                hide-details="true"
                                label="Username"
                                prepend-inner-icon="mdi-account"
                                variant="outlined"
                                @input="clearError"
                            />

                            <v-text-field
                                class="mt-5"
                                v-model="password"
                                :append-inner-icon="visible ? 'mdi-eye-off' : 'mdi-eye'"
                                :type="visible ? 'text' : 'password'"
                                :rules="[v => !!v]"
                                density="compact"
                                label="Password"
                                prepend-inner-icon="mdi-lock-outline"
                                variant="outlined"
                                @click:append-inner="visible = !visible"
                                @input="clearError"
                            />

                            <v-btn
                                :disabled="!username || !password || loading"
                                :loading="loading"
                                class="mb-6"
                                color="primary"
                                size="large"
                                block
                                @click="handleLogin"
                            >
                                Log In
                            </v-btn>

                        </v-card>

                        <v-alert
                            v-if="error"
                            class="text-center font-weight-bold text-overline justify-center"
                            color="error"
                            density="compact"
                            elevation="1"
                            width="400"
                            icon="mdi-alert"
                            style="
                                position: absolute;
                                top: calc(100% + 16px);
                                left: 0;
                                right: 0;
                            "
                        >
                            {{ error }}
                        </v-alert>
                    </div>
                </v-col>
            </v-row>

        </v-container>
    </v-main>
</template>


<script setup>
    import { ref, computed } from 'vue'
    import { useRouter } from 'vue-router'
    import { useAuthStore } from '@/stores/authStore'
    import DateTime from '@/components/DateTime.vue'
    import { useAppStore } from '@/stores/app'
    import { useTheme } from 'vuetify'

    const username = ref('')
    const password = ref('')
    const visible = ref(false)
    const authStore = useAuthStore()
    const router = useRouter()
    const error = computed(() => authStore.error)
    const loading = computed(() => authStore.isLoading)

    const handleLogin = async () => {
        const success = await authStore.login(username.value, password.value)
        if (success) {
            router.push('/liveview')
        }
    }

    const clearError = () => {
        if (authStore.error) {
            authStore.error = null;
        }
    };

    const appStore = useAppStore()
    const vuetifyTheme = useTheme()

    const isDark = computed({
        get: () => appStore.darkMode,
        set: (val) => {
            appStore.setDarkMode(val)
            vuetifyTheme.global.name.value = val ? 'dark' : 'light'
        }
    })

    const toggleTheme = () => {
        isDark.value = !isDark.value
    }

</script>

<style>
    .theme-switch-wrapper {
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 8px 12px;
        border-radius: 24px;
        width: fit-content;
        margin-left: 10px;
    }
</style>