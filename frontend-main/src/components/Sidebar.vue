<template>
    <v-navigation-drawer
        permanent
        expand-on-hover
        fixed
        :rail="appStore.sidebar.isRail"
        @update:rail="onRailUpdate"
        @update:expand-on-hover="onExpandUpdate"
        width="256"
        :temporary="false"
        disable-resize-watcher
        disable-route-watcher
        style="z-index: 1005;"
    >

        <v-list
            class="d-flex flex-column justify-center"
            style="height: 100%; padding-bottom: 200px;"
            min-height="830"
        >
            <v-list-item
                class="d-flex flex-column align-center text-center"
                :class="{ 'hidden-datetime': appStore.sidebar.isRail }"
            >
                <template v-slot:title>
                    <span :style="{ fontSize: '1.1rem' }">{{ authStore.username }}</span>
                </template>
                <template v-slot:subtitle>
                    <span :style="{ fontSize: '1rem' }">{{ authStore.role === 'ROLE_ADMIN' ? 'Admin' :
                        (authStore.role
                        === 'ROLE_PHYSICIAN' ?
                        'Physician' :
                        '') }}</span>
                </template>
            </v-list-item>

            <v-list-item
                class="mb-10"
                :class="{ 'hidden-datetime': !appStore.shouldShowSidebarContent }"
            >
                <DateTime size="16" />
            </v-list-item>
            <v-list-item
                class="logo-list-item mb-3 mt-n1"
                :style="{ height: '64px' }"
            >
                <div
                    class="logo-container"
                    @click="handleLogoClick"
                >
                    <img
                        src="@/assets/MediMonLogo.png"
                        alt="MediMon Logo"
                        class="logo-image"
                        :class="{ 'logo-rail': appStore.sidebar.isRail }"
                    >
                </div>
            </v-list-item>

            <v-list></v-list>
            <v-list></v-list>
            <v-divider></v-divider>
            <v-list></v-list>

            <v-list-item
                to="/liveview"
                title="Live-View"
                prepend-icon="mdi-heart-pulse"
            ></v-list-item>
            <v-list-item
                to="/thresholds"
                title="Thresholds"
                prepend-icon="mdi-heart-cog"
            ></v-list-item>
            <v-list-item
                to="/patients"
                title="Patients"
                prepend-icon="mdi-account-heart"
            ></v-list-item>

            <v-list-item
                to="/clients"
                title="Clients"
                prepend-icon="mdi-raspberry-pi"
            ></v-list-item>
            <v-list-item
                v-if="!isNotAdmin"
                to="/users"
                title="Users"
                prepend-icon="mdi-account-group"
            ></v-list-item>

            <v-list></v-list>
            <v-list></v-list>
            <v-list></v-list>

            <v-divider></v-divider>
            <v-list-item
                title="Logout"
                prepend-icon="mdi-logout"
                @click="handleLogout"
            ></v-list-item>

            <v-divider></v-divider>

            <div class="theme-switch-container">
                <v-list-item class="theme-switch-item">
                    <div
                        class="d-flex align-center justify-center"
                        :class="{ 'full-width-grid': appStore.shouldShowSidebarContent }"
                        style="width: 100%;"
                    >
                        <!-- Light Icon -->
                        <div
                            v-if="appStore.shouldShowSidebarContent"
                            class="icon"
                        >
                            <v-icon
                                icon="mdi-weather-sunny"
                                size="x-small"
                            ></v-icon>
                        </div>

                        <!-- Switch -->
                        <div class="switch">
                            <v-switch
                                v-if="appStore.shouldShowSidebarContent"
                                v-model="isDark"
                                hide-details
                                inset
                                density="compact"
                                @click="toggleTheme"
                            ></v-switch>

                            <!-- Rail-Modus Icon -->
                            <v-icon
                                v-if="!appStore.shouldShowSidebarContent"
                                :icon="isDark ? 'mdi-weather-night' : 'mdi-weather-sunny'"
                                size="x-small"
                                @click="toggleTheme"
                            ></v-icon>
                        </div>

                        <!-- Dark Icon -->
                        <div
                            v-if="appStore.shouldShowSidebarContent"
                            class="icon"
                        >
                            <v-icon
                                icon="mdi-weather-night"
                                size="x-small"
                            ></v-icon>
                        </div>
                    </div>
                </v-list-item>
            </div>
        </v-list>


    </v-navigation-drawer>

    <!-- secret admin dialog for testing -->
    <div
        v-if="adminDialog"
        ref="adminWindow"
        class="admin-window"
        :style="{
            left: dialogPosition.x + 'px',
            top: dialogPosition.y + 'px',
            zIndex: 1006
        }"
    >
        <v-card @mousedown="startDrag">
            <v-card-title
                class="d-flex justify-space-between align-center"
                style="cursor: move;"
            >
                <span class="headline">Admin Actions</span>
                <v-btn
                    icon="mdi-close"
                    variant="text"
                    @click="adminDialog = false"
                ></v-btn>
            </v-card-title>

            <v-divider></v-divider>

            <v-card-text class="mt-4 d-flex flex-column align-center">
                <v-switch
                    v-model="alarmsEnabled"
                    color="primary"
                    hide-details
                    inset
                    :label="`Alarms:`"
                >
                    <template v-slot:append>
                        <span
                            class="text-h6 ml-n2 font-weight-bold"
                            :class="alarmsEnabled ? 'text-success' : 'text-error'"
                        >
                            {{ alarmsEnabled ? 'ACTIVE' : 'INACTIVE' }}
                        </span>
                    </template>
                </v-switch>


                <p class="text-h6  mt-2 text-center text-error font-weight-bold">
                    Only for presentation and testing purposes

                </p>
            </v-card-text>

            <v-divider class="mt-2"></v-divider>

            <v-card-actions class="justify-center pa-3">
                <v-btn
                    color="warning"
                    variant="elevated"
                    @click="triggerTestAlarm"
                    :disabled="!alarmsEnabled"
                    prepend-icon="mdi-alert"
                    class="mx-2"
                >
                    Test Alarm
                </v-btn>
                <v-btn
                    variant="text"
                    @click="adminDialog = false"
                    class="mx-2"
                >
                    Close
                </v-btn>
            </v-card-actions>
        </v-card>
    </div>
</template>

<script setup>
    import { ref, computed } from 'vue';
    import DateTime from '@/components/DateTime.vue';
    import { useAuthStore } from '@/stores/authStore'
    import { useAppStore } from '@/stores/app'
    import { useRouter } from 'vue-router'
    import { useTheme } from 'vuetify'
    import { useAlarmStore } from '@/stores/alarmStore'
    import { useLiveDataStore } from '@/stores/liveDataStore';

    const router = useRouter()
    const authStore = useAuthStore()
    const appStore = useAppStore()
    const vuetifyTheme = useTheme()
    const alarmStore = useAlarmStore()
    const liveDataStore = useLiveDataStore()

    const isNotAdmin = computed(() => {
        return authStore.role !== 'ROLE_ADMIN';
    });

    const alarmsEnabled = computed({
        get: () => alarmStore.alarmsEnabled,
        set: (value) => alarmStore.toggleAlarms()
    })
    const adminDialog = computed({
        get: () => appStore.adminDialogOpen,
        set: (value) => appStore.setAdminDialogOpen(value)
    })

    const dialogPosition = computed({
        get: () => appStore.adminDialogPosition,
        set: (position) => appStore.setAdminDialogPosition(position)
    })

    const adminWindow = ref(null)
    const isDragging = ref(false)
    const dragStart = ref({ x: 0, y: 0 })

    const startDrag = (event) => {
        isDragging.value = true
        dragStart.value = {
            x: event.clientX - dialogPosition.value.x,
            y: event.clientY - dialogPosition.value.y
        }

        window.addEventListener('mousemove', onDrag)
        window.addEventListener('mouseup', stopDrag)
    }
    const onDrag = (event) => {
        if (!isDragging.value) return

        const newPosition = {
            x: event.clientX - dragStart.value.x,
            y: event.clientY - dragStart.value.y
        }

        dialogPosition.value = newPosition
    }

    const stopDrag = () => {
        isDragging.value = false
        window.removeEventListener('mousemove', onDrag)
        window.removeEventListener('mouseup', stopDrag)
    }


    const handleLogoClick = () => {
        if (authStore.role === 'ROLE_ADMIN') {
            adminDialog.value = true
        }
    } 
    
    const triggerTestAlarm = () => {
        alarmStore.triggerTestAlarm()
    }

    const onRailUpdate = (value) => {
        appStore.setSidebarRail(value);
    };

    const onExpandUpdate = (value) => {
        appStore.setSidebarExpanded(value);
    };

    const handleLogout = () => {
        authStore.logout()
        liveDataStore.disconnectWebSocket()
        router.push('/login')
    }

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

<style scoped>
    .admin-window {
        position: fixed;
        width: 300px;
        max-width: 80%;
        box-shadow: 0px 0px 20px rgba(0, 0, 0, 0.2);
        cursor: default;
        user-select: none;
    }

    .admin-window .v-card {
        cursor: default;
    }

    .admin-window .v-card-title {
        background-color: #f5f5f5;
        padding: 0px 16px;
    }

    .v-theme--dark .admin-window .v-card-title {
        background-color: #333;
    }

    .logo-list-item {

        display: flex;
        justify-content: center;
        align-items: center;
        height: 64px;
        transition: all 0.3s ease;
        padding: 0;
    }

    .logo-container {
        display: flex;
        justify-content: center;
        align-items: center;
        width: 100%;
        height: 100%;
    }

    .logo-image {
        max-height: 50%;
        max-width: 50%;
        object-fit: contain;
        transition: all 0.2s ease;

    }

    .logo-rail {
        max-height: 32px !important;
        max-width: 32px !important;
    }

    .hidden-datetime {
        opacity: 0;
        visibility: hidden;
        min-height: 48px;
        pointer-events: none;
        transition: all 0.2s ease;

    }

    .v-list-item:not(.hidden-datetime) {
        opacity: 1;
        visibility: visible;
        transition: all 0.2s ease;

    }

    .full-width-grid {
        display: grid;
        grid-template-columns: auto 1fr auto;
        align-items: center;
        justify-content: center;
        gap: 8px;
    }

    .icon {
        display: flex;
        justify-content: center;
    }

    .switch {
        display: flex;
        justify-content: center;
    }

    .theme-switch-container {
        position: absolute;
        bottom: 0;
        width: 100%;
        height: 48px;
        border-top: 1px solid rgba(0, 0, 0, 0.12);
        display: flex;
        align-items: center;
    }

    .v-theme--dark .theme-switch-container {
        border-top: 1px solid rgba(255, 255, 255, 0.12);
    }

    .theme-switch-item {
        width: 100%;
    }

    .medimon-container {
        position: absolute;
        top: 0;
        width: 100%;
        height: 48px;
        border-bottom: 1px solid rgba(0, 0, 0, 0.12);
        display: flex;
        align-items: center;
    }

</style>