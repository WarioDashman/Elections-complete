<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { logout } from '@/services/accountService'
import ModalComponent from '@/components/ModalComponent.vue'
import NotificationBellComponent from '@/components/Layout/NotificationBellComponent.vue'
import { useDarkMode } from '@/composables/useDarkMode'

const { isDark, toggle: toggleDark } = useDarkMode()

const AVATAR_COLORS: Record<string, string> = {
  '#C3A456': '#15365F',
  '#15365F': '#ffffff',
  '#2563eb': '#ffffff',
  '#16a34a': '#ffffff',
  '#dc2626': '#ffffff',
  '#9333ea': '#ffffff',
  '#0891b2': '#ffffff',
  '#374151': '#ffffff',
}

const avatarColor = ref('#C3A456')

const avatarTextColor = computed(
  () => AVATAR_COLORS[avatarColor.value] ?? '#15365F'
)

function syncAvatarColor() {
  const saved = localStorage.getItem('account_avatar_color')
  if (saved && AVATAR_COLORS[saved]) avatarColor.value = saved
}

onMounted(() => {
  syncAvatarColor()
  window.addEventListener('storage', syncAvatarColor)
})

onUnmounted(() =>
  window.removeEventListener('storage', syncAvatarColor)
)

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// ── Search ────────────────────────────────────────────────────────────────────
const searchQuery = ref('')
const searchInputRef = ref<HTMLInputElement | null>(null)

function submitSearch() {
    const q = searchQuery.value.trim()
    if (q) {
      router.push({ path: '/search', query: { q } })
      searchQuery.value = ''
    }
}

onMounted(() => {
    const handler = (e: KeyboardEvent) => {
        if (e.key === '/' && !(e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement)) {
            e.preventDefault()
            searchInputRef.value?.focus()
        }
    }
    window.addEventListener('keydown', handler)
    onUnmounted(() => window.removeEventListener('keydown', handler))
})

const showLogoutModal = ref(false)
const isLoggingOut = ref(false)

/* MOBILE MENU */
const mobileMenuOpen = ref(false)

function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
}

async function confirmLogout() {
  isLoggingOut.value = true

  try {
    await logout()
    authStore.clearAccount()
    router.push('/login')
  } finally {
    isLoggingOut.value = false
    showLogoutModal.value = false
    closeMobileMenu()
  }
}

function isActive(path: string) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

const navLinks = [
  { to: '/partylist', label: 'Partijen' },
  { to: '/forums', label: 'Forums' },
  { to: '/nieuws', label: 'Nieuws' },
  { to: '/stemwijzer', label: 'Stemwijzer' },
  { to: '/compare', label: 'Vergelijken' },
  { to: '/partijprogramma', label: "Programma's" },
  { to: '/debattenkalender', label: 'Debatten' },
  { to: '/peilingen', label: 'Peilingen' },
  { to: '/democratie', label: 'Over democratie' },
]

const navLinks = [
  { to: '/partylist', label: 'Partijen' },
  { to: '/forums', label: 'Forums' },
  { to: '/nieuws', label: 'Nieuws' },
  { to: '/stemwijzer', label: 'Stemwijzer' },
  { to: '/compare', label: 'Vergelijken' }
]
</script>

<template>
  <nav class="bg-[#15365F] sticky top-0 z-50">
    <div class="px-6 md:px-8 h-18 flex items-center justify-between">

      <!-- Brand -->
      <RouterLink
        to="/"
        class="text-white font-bold text-lg tracking-wide no-underline hover:text-[#C3A456] transition-colors duration-200"
      >
        Democratie?
      </RouterLink>

      <!-- Desktop nav -->
      <div class="hidden md:flex items-center gap-2">
        <RouterLink
          v-for="link in navLinks"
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

      <!-- Desktop auth -->
      <div class="hidden md:flex items-center gap-3">
        <template v-if="authStore.isLoggedIn">
          <RouterLink
            to="/account"
            class="flex items-center gap-2 text-white/70 text-base no-underline hover:text-white transition-colors duration-200"
          >
            <span
              class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold"
              :style="{ backgroundColor: avatarColor, color: avatarTextColor }"
            >
              {{ authStore.account?.name?.charAt(0).toUpperCase() }}
            </span>

            {{ authStore.account?.name }}
          </RouterLink>

          <button
            class="px-4 py-2 text-base font-medium text-white/80 border border-white/30 rounded
                   hover:bg-white/10 hover:text-white transition-colors duration-200 cursor-pointer"
            @click="showLogoutModal = true"
          >
            Uitloggen
          </button>
        </template>

        <template v-else>
          <RouterLink
            to="/login"
            class="px-4 py-2 text-base font-medium no-underline transition-colors duration-200"
            :class="isActive('/login')
              ? 'text-[#C3A456]'
              : 'text-white/70 hover:text-white'"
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

  <!-- Logout confirmation -->
  <ModalComponent
    v-if="showLogoutModal"
    title="Uitloggen?"
    description="Weet je zeker dat je wilt uitloggen?"
    confirm-text="Uitloggen"
    :loading="isLoggingOut"
    @confirm="confirmLogout"
    @cancel="showLogoutModal = false"
  />
</template>
