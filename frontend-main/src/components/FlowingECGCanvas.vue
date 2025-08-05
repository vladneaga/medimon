<template>
    <canvas
        ref="canvas"
        class="ecg-canvas"
    />
</template>

<script setup>
    import { onMounted, onUnmounted, ref, watch } from 'vue';
    import { useLiveDataStore } from '@/stores/liveDataStore';
    import { useTheme } from 'vuetify'

    const theme = useTheme()
    const isDark = computed(() => theme.global.name.value === 'dark')

    const canvas = ref(null);
    const ctx = ref(null);
    const buffer = [];
    
    const liveStore = useLiveDataStore();

    let isActive = true;

    let frameCount = 0;
    let lastFpsUpdateTime = performance.now();
    
    let lastRaw = 0;
    // should adjust automatically 
    let currentFps = 144;
    // how much data the client sends ... idk how much, noone knows how much, its a mystery maybe it works maybe it doesn't
    const dataRatePerSecond = 100;
    const maxBuffer = dataRatePerSecond * 5;

    let idealDataPointsPerFrame = dataRatePerSecond / currentFps;
    let dataConsumptionError = 0;

    onMounted(() => {
        const cvs = canvas.value;
        ctx.value = cvs.getContext('2d');

        liveStore.ecgData = [];
        
        const resize = () => {
            cvs.width = 1100;
            cvs.height = 300;
            ctx.value.clearRect(0, 0, cvs.width, cvs.height);
        };
        resize();

    onUnmounted(() => {
        isActive = false;
    });

        watch(
            () => liveStore.ecgData,
            (newData) => {
                if (Array.isArray(newData) && newData.length > 0) {
                    buffer.push(...newData);

                    if (buffer.length > maxBuffer) {
                        buffer.splice(0, buffer.length - maxBuffer);
                    }
                }

            },
            { immediate: true }
        );

        requestAnimationFrame(draw);
    });

    function draw() {
        if(!isActive) return;
        const cvs = canvas.value;
        const context = ctx.value;
        const width = cvs.width;
        const height = cvs.height;

        frameCount++;
        const now = performance.now();
        if (now - lastFpsUpdateTime >= 1000) {
            currentFps = frameCount;

            idealDataPointsPerFrame = dataRatePerSecond / currentFps;
            frameCount = 0;
            lastFpsUpdateTime = now;
        }


        let actualDrawSpeed = Math.floor(idealDataPointsPerFrame);
        dataConsumptionError += (idealDataPointsPerFrame - actualDrawSpeed);


        if (dataConsumptionError >= 1) {
            actualDrawSpeed += 1;
            dataConsumptionError -= 1;
        }

        actualDrawSpeed = Math.max(1, actualDrawSpeed);

        const img = context.getImageData(actualDrawSpeed, 0, width - actualDrawSpeed, height);
        context.clearRect(0, 0, width, height);
        context.putImageData(img, 0, 0);

        context.clearRect(width - actualDrawSpeed, 0, actualDrawSpeed, height);

        const gradientDark = context.createLinearGradient(0, height, 0, 0); 
        gradientDark.addColorStop(0.25, '#0d426e'); // unten
        gradientDark.addColorStop(0.5, '#1976D2');  // guess
        gradientDark.addColorStop(1, '#70beff'); // oben

        context.strokeStyle = isDark.value ? gradientDark : gradientDark;
        context.lineWidth = 3;
        context.lineJoin = 'round';
        context.lineCap = 'round';
  
        
        context.beginPath();

        const yStart = scaleY(lastRaw, height);
        context.moveTo(width - actualDrawSpeed, yStart);


        for (let i = 0; i < actualDrawSpeed; i++) {
            const raw = buffer.length > 0 ? buffer.shift() : lastRaw;
            const y = scaleY(raw, height);

            context.lineTo(width - actualDrawSpeed + i, y);
            lastRaw = raw;
        }

        context.stroke();
        requestAnimationFrame(draw);
    }

    function scaleY(value, height) {
        const minVal = -1000000;
        const maxVal = 1000000;
        return height - ((value - minVal) / (maxVal - minVal)) * height;
    }

</script>

<style>

    .ecg-canvas {
        width: 100%;
        height: 100%;
        display: block;
    }

</style>