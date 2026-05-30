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
    '#C3A456': '#15365F', '#15365F': '#ffffff', '#2563eb': '#ffffff',
    '#16a34a': '#ffffff', '#dc2626': '#ffffff', '#9333ea': '#ffffff',
    '#0891b2': '#ffffff', '#374151': '#ffffff',
}
const avatarColor = ref('#C3A456')
const avatarTextColor = computed(() => AVATAR_COLORS[avatarColor.value] ?? '#15365F')

function syncAvatarColor() {
    const saved = localStorage.getItem('account_avatar_color')
    if (saved && AVATAR_COLORS[saved]) avatarColor.value = saved
}

onMounted(() => {
    syncAvatarColor()
    window.addEventListener('storage', syncAvatarColor)
})
onUnmounted(() => window.removeEventListener('storage', syncAvatarColor))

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

async function confirmLogout() {
  isLoggingOut.value = true
  try {
    await logout()
    authStore.clearAccount()
    router.push('/login')
  } finally {
    isLoggingOut.value = false
    showLogoutModal.value = false
  }
}

function isActive(path: string) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

const navLinks = [
  { to: '/partylist', label: 'Partijen' },
  { to: '/zetelverdeling', label: 'Zetelverdeling' },
  { to: '/map', label: 'Kaart' },
  { to: '/forums', label: 'Forums' },
  { to: '/nieuws', label: 'Nieuws' },
  { to: '/stemwijzer', label: 'Stemwijzer' },
  { to: '/compare', label: 'Vergelijken' },
  { to: '/partijprogramma', label: "Programma's" },
  { to: '/debattenkalender', label: 'Debatten' },
  { to: '/peilingen', label: 'Peilingen' },
  { to: '/democratie', label: 'Over democratie' },
]
</script>

<template>
  <header class="sticky top-0 z-50 bg-[var(--primary)] shadow-lg">

    <!-- Top row: brand · search · auth — three equal columns so search is truly centred -->
    <div class="px-6 grid grid-cols-[1fr_auto_1fr] items-center h-14 border-b border-white/10 gap-4">

      <!-- Brand (left col) -->
      <RouterLink
        to="/"
        class="flex items-center gap-2 text-white font-bold text-xl tracking-wide no-underline hover:text-[var(--accent)] transition-colors duration-200 justify-self-start"
      >
        <i class="fas fa-landmark text-[var(--accent)] text-base shrink-0"></i>
        Democratie?
      </RouterLink>

      <!-- Search (centre col — expands on focus) -->
      <form @submit.prevent="submitSearch" class="w-52 focus-within:w-80 transition-[width] duration-300 ease-in-out">
        <div class="relative">
          <i class="fas fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-white/30 text-xs pointer-events-none" />
          <input
            ref="searchInputRef"
            v-model="searchQuery"
            type="search"
            placeholder="Zoeken… (druk / om te focussen)"
            class="w-full pl-8 pr-3 py-1.5 rounded-lg bg-white/10 text-white placeholder:text-white/30 text-sm outline-none focus:bg-white/20 focus:ring-1 focus:ring-[var(--accent)]/60 transition-colors border border-transparent focus:border-[var(--accent)]/40"
          />
        </div>
      </form>

      <!-- Auth (right col) -->
      <div class="flex items-center gap-2 justify-self-end">
        <button
          @click="toggleDark"
          :title="isDark ? 'Lichtmodus' : 'Donkermodus'"
          class="w-8 h-8 flex items-center justify-center rounded-lg text-white/60 hover:text-white hover:bg-white/10 transition-colors duration-200 cursor-pointer"
        >
          <i :class="isDark ? 'fas fa-sun' : 'fas fa-moon'" class="text-sm" />
        </button>
        <NotificationBellComponent v-if="authStore.isLoggedIn" />

        <template v-if="authStore.isLoggedIn">
          <RouterLink
            to="/account"
            class="flex items-center gap-2 text-white/70 text-sm no-underline hover:text-white transition-colors duration-200 px-2 py-1 rounded-lg hover:bg-white/10"
          >
            <span
              class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold shrink-0"
              :style="{ backgroundColor: avatarColor, color: avatarTextColor }"
            >
              {{ authStore.account?.name?.charAt(0).toUpperCase() }}
            </span>
            <span class="hidden lg:inline">{{ authStore.account?.name }}</span>
          </RouterLink>
          <button
            class="px-3 py-1.5 text-sm font-medium text-white/70 border border-white/20 rounded-lg
                   hover:bg-white/10 hover:text-white transition-colors duration-200 cursor-pointer"
            @click="showLogoutModal = true"
          >
            Uitloggen
          </button>
        </template>

        <template v-else>
          <RouterLink
            to="/login"
            class="px-3 py-1.5 text-sm font-medium no-underline transition-colors duration-200 rounded-lg hover:bg-white/10"
            :class="isActive('/login') ? 'text-[var(--accent)]' : 'text-white/70 hover:text-white'"
          >
            Inloggen
          </RouterLink>
          <RouterLink
            to="/register"
            class="px-3 py-1.5 text-sm font-medium bg-[var(--accent)] text-[var(--primary)] rounded-lg no-underline
                   hover:bg-[#d4b96a] transition-colors duration-200 font-semibold"
          >
            Registreren
          </RouterLink>
        </template>
      </div>
    </div>

    <!-- Bottom row: nav links -->
    <nav class="flex items-center justify-center px-6 h-10 gap-1 overflow-x-auto">
      <RouterLink
        v-for="link in navLinks"
        :key="link.to"
        :to="link.to"
        class="relative shrink-0 px-4 h-10 flex items-center text-sm font-medium no-underline transition-colors duration-200 whitespace-nowrap"
        :class="isActive(link.to)
          ? 'text-[var(--accent)] after:absolute after:bottom-0 after:left-0 after:right-0 after:h-0.5 after:bg-[var(--accent)]'
          : 'text-white/60 hover:text-white'"
      >
        {{ link.label }}
      </RouterLink>
    </nav>

  </header>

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
