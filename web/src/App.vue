<script setup lang="ts">
import { onMounted } from 'vue'
import FooterComponent from './components/Layout/FooterComponent.vue'
import NavBarComponent from './components/Layout/NavBarComponent.vue'
import ToastContainerComponent from './components/ToastContainerComponent.vue'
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
  <div class="min-h-screen flex flex-col">
    <NavBarComponent />
    <main class="flex-1 flex flex-col">
      <RouterView />
    </main>
    <FooterComponent />
  </div>
  <ToastContainerComponent />
</template>
