<template>
  <Sidebar />
  <v-container
    fluid
    class="fill-height pa-0"
  >
    <v-layout class="fill-height">

      <v-main
        class="d-flex justify-center align-center fill-height mx-auto"
        max-width="1200"
        max-height="1000"
      >
        <!-- we can remove d-flex later to have table adjust to its size -->
        <div
          class="d-flex flex-column fill-height "
          style="width: 100%;"
        >
          <v-toolbar
            density="compact"
            color="white"
            height="150"
            title="Data History"
            class="bg-transparent"
          ></v-toolbar>
          <div style="flex: 1 1 70%; display: flex; justify-content: center; align-items: center;">
            <v-container
              fluid
              class="fill-height"
              min-height="500"
            >
              <v-row class="fill-height">
                <!-- UPPER LAYER -->
                <v-alert
                  type="info"
                  variant="tonal"
                  class="mb-4 subtitle-1"
                >
                  Select the patient to see their history.
                </v-alert>
                <!-- LOWER LAYER -->
                <v-col
                  cols="12"
                  style="height: 70%;"
                >
                  <v-card
                    color="#ffffff"
                    elevation="2"
                    class="fill-height"
                    min-height="730"
                    max-height="730"
                  >
                    <template v-slot:text>
                      <v-text-field
                        v-model="search"
                        label="Search"
                        prepend-inner-icon="mdi-magnify"
                        variant="outlined"
                        hide-details
                        single-line
                      ></v-text-field>
                    </template>
                    <v-sheet>
                      <v-data-table
                        :headers="headers"
                        :items="patients"
                        :search="search"
                        @click:row="onRowClick"
                        hover
                        class="clickable-rows"
                      >
                      </v-data-table>
                    </v-sheet>
                  </v-card>
                </v-col>
              </v-row>
            </v-container>
          </div>
        </div>
      </v-main>
    </v-layout>

    <!-- Data History Dialog -->
    <DataHistoryDialog ref="dataHistoryDialog" />
  </v-container>
</template>

<script setup>
  import Sidebar from '@/components/Sidebar.vue';
  import DataHistoryDialog from '@/components/DataHistoryDialog.vue';
  import { usePatientStore } from '@/stores/patientStore';
  import { ref } from 'vue'

  const patientStore = usePatientStore()
  const patients = patientStore.patients
  const search = ref('')
  const dataHistoryDialog = ref(null)

  const onRowClick = (event, { item }) => {
    // Set selected patient in store (if still needed)
    patientStore.setSelectedPatient(item)
    
    // Open the history dialog
    dataHistoryDialog.value.open(item)
  }

  const headers = [
    { title: 'First Name', key: 'firstname', align: 'start' },
    { title: 'Last Name', key: 'lastname' },
    { title: 'Date of Birth', key: 'dateOfBirth' },
    { title: 'Admission Date', key: 'admissionDate'},
  ]

  const DEFAULT_RECORD = {
    firstname: '',
    lastname: '',
    dateOfBirth: '',
    admissionDate: '',
  }
</script>

<style scoped>
  .clickable-rows :deep(tbody tr) {
    cursor: pointer;
  }

  .clickable-rows :deep(tbody tr:hover) {
    background-color: rgba(0, 0, 0, 0.04);
  }
</style>