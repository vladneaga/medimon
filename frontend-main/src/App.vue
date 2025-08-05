<template>
  <v-app>
    <router-view />
    <AppSnackbar />
    <AlarmDialog />
  </v-app>
</template>

<script setup>
  import AppSnackbar from '@/components/Snackbar.vue'
  import AlarmDialog from '@/components/AlarmDialog.vue'
</script>
