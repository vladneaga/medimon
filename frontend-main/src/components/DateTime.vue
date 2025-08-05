<template>
  <div style="text-align: center;">
    <h4 class="text-body-3 font-weight-light mt-3">{{ currentDate }}</h4>
    <h2 class="mt-n2">{{ currentTime }}</h2>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, defineProps } from 'vue';

const props = defineProps({
  size: {
    type: [String, Number],
    default: 16, 
  },
});

const currentDate = ref('');
const currentTime = ref('');
let intervalId;

const updateTime = () => {
  const date = new Date();
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const year = date.getFullYear();
  currentDate.value = `${day}.${month}.${year}`;

  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  currentTime.value = `${hours}:${minutes}:${seconds}`;
};

onMounted(() => {
  updateTime();
  intervalId = setInterval(updateTime, 1000);
});

onUnmounted(() => {
  clearInterval(intervalId);
});
</script>

