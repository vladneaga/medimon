<template>
    <v-container class="fill-height d-flex align-center justify-center">
        <v-card
            width="500"
            class="pa-6 text-center bg-transparent"
            variant="flat"
        >
            <v-icon
                color="error"
                size="100"
            >mdi-alert-circle-outline</v-icon>
            <v-card-title class="text-h4 justify-center">Access Denied</v-card-title>
            <v-card-text>
                <p class="text-body-1">
                    You must be logged in to see this page.
                </p>
                <v-btn
                    color="red-darken-3"
                    class="mt-6"
                    size="large"
                    @click="redirectToLogin"
                >
                    Back to Login
                </v-btn>
                <p class="text-body-1 mt-7">
                    You will be redirected to the login page in {{ countdown }} seconds.
                </p>
            </v-card-text>
        </v-card>
    </v-container>
</template>

<script setup>
    import { useRouter } from 'vue-router'
    import { onMounted, ref, onUnmounted } from 'vue'

    const router = useRouter()
    const countdown = ref(10)
    let timer = null

    const redirectToLogin = () => {
        router.push('/login')
    }

    onMounted(() => {
        timer = setInterval(() => {
            countdown.value--
            if (countdown.value <= 0) {
                clearInterval(timer)
                redirectToLogin()
            }
        }, 1000)
    })

    onUnmounted(() => {
        if (timer) {
            clearInterval(timer)
        }
    })
</script>