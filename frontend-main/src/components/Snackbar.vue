<script setup>
    import { useNotificationStore } from '@/stores/notificationStore' 

    const notificationStore = useNotificationStore()
</script>

<template>
    <v-snackbar
        v-model="notificationStore.snackbar"
        :color="notificationStore.snackbarColor"
        timeout="3000"
        location="bottom"
        @update:model-value="!notificationStore.snackbar && notificationStore.hideSnackbar()"
    >
        {{ notificationStore.snackbarText }}
        <template v-slot:actions>
            <v-btn
                color="white"
                variant="text"
                @click="notificationStore.hideSnackbar()"
            >
                Close
            </v-btn>
        </template>
    </v-snackbar>
</template>