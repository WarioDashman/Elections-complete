<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { logout } from '@/services/accountService'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

async function handleLogout() {
  await logout()
  authStore.clearAccount()
  router.push('/login')
}

function isActive(path: string) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}
</script>

<template>
  <nav class="bg-[#15365F] px-8 py-0 flex items-center justify-between h-18 shrink-0 sticky top-0 z-50">

    <!-- Brand -->
    <RouterLink
      to="/"
      class="text-white font-bold text-lg tracking-wide no-underline hover:text-[#C3A456] transition-colors duration-200 shrink-0"
    >
      Democratie?
    </RouterLink>

    <!-- Nav links -->
    <div class="flex items-center gap-2">
      <RouterLink
        v-for="link in [
          { to: '/partylist', label: 'Partijen' },
          { to: '/forums', label: 'Forums' },
          { to: '/nieuws', label: 'Nieuws' },
          { to: '/stemwijzer', label: 'Stemwijzer' },
          { to: '/compare', label: 'Vergelijken' }
        ]"
        :key="link.to"
        :to="link.to"
        class="relative px-6 h-18 flex items-center text-base font-medium no-underline transition-colors duration-200"
        :class="isActive(link.to)
          ? 'text-[#C3A456] after:absolute after:bottom-0 after:left-0 after:right-0 after:h-0.5 after:bg-[#C3A456]'
          : 'text-white/70 hover:text-white'"
      >
        {{ link.label }}
      </RouterLink>
    </div>

    <!-- Auth -->
    <div class="flex items-center gap-3">
      <template v-if="authStore.isLoggedIn">
        <RouterLink
          to="/account"
          class="flex items-center gap-2 text-white/70 text-base no-underline hover:text-white transition-colors duration-200"
        >
          <span class="w-7 h-7 rounded-full bg-[#C3A456] flex items-center justify-center text-xs font-bold text-[#15365F]">
            {{ authStore.account?.name?.charAt(0).toUpperCase() }}
          </span>
          {{ authStore.account?.name }}
        </RouterLink>
        <button
          class="px-4 py-2 text-base font-medium text-white/80 border border-white/30 rounded
                 hover:bg-white/10 hover:text-white transition-colors duration-200 cursor-pointer"
          @click="handleLogout"
        >
          Uitloggen
        </button>
      </template>

      <template v-else>
        <RouterLink
          to="/login"
          class="px-4 py-2 text-base font-medium no-underline transition-colors duration-200"
          :class="isActive('/login') ? 'text-[#C3A456]' : 'text-white/70 hover:text-white'"
        >
          Inloggen
        </RouterLink>
        <RouterLink
          to="/register"
          class="px-4 py-2 text-base font-medium bg-[#C3A456] text-[#15365F] rounded no-underline
                 hover:bg-[#d4b96a] transition-colors duration-200"
        >
          Registreren
        </RouterLink>
      </template>
    </div>

  </nav>
</template>
