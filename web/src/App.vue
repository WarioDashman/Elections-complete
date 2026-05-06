<script setup lang="ts">
import { onMounted } from 'vue'
import FooterComponent from './components/FooterComponent.vue'
import NavBarComponent from './components/NavBarComponent.vue'
import { useAuthStore } from './stores/authStore'
import { getMe } from './services/authenticationService'

const authStore = useAuthStore()

onMounted(async () => {
    try {
        const account = await getMe()
        authStore.setAccount(account)
    } catch {
        authStore.clearAccount()
    }
})
</script>

<template>
  <NavBarComponent />
  <RouterView />
  <FooterComponent />
</template>
