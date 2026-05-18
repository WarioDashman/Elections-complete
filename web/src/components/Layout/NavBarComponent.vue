<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { logout } from '@/services/accountService'
import ModalComponent from '@/components/ModalComponent.vue'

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

      <!-- Hamburger button -->
      <button
        class="md:hidden flex flex-col justify-center gap-1.5 w-10 h-10"
        @click="toggleMobileMenu"
      >
        <span
          class="block h-0.5 w-6 bg-white transition-all duration-300"
          :class="mobileMenuOpen ? 'rotate-45 translate-y-2' : ''"
        />

        <span
          class="block h-0.5 w-6 bg-white transition-all duration-300"
          :class="mobileMenuOpen ? 'opacity-0' : ''"
        />

        <span
          class="block h-0.5 w-6 bg-white transition-all duration-300"
          :class="mobileMenuOpen ? '-rotate-45 -translate-y-2' : ''"
        />
      </button>
    </div>

    <!-- Mobile menu -->
    <transition
      enter-active-class="transition duration-200 ease-out"
      enter-from-class="opacity-0 -translate-y-2"
      enter-to-class="opacity-100 translate-y-0"
      leave-active-class="transition duration-150 ease-in"
      leave-from-class="opacity-100 translate-y-0"
      leave-to-class="opacity-0 -translate-y-2"
    >
      <div
        v-if="mobileMenuOpen"
        class="md:hidden border-t border-white/10 px-6 pb-6 bg-[#15365F]"
      >
        <!-- Nav links -->
        <div class="flex flex-col pt-4">
          <RouterLink
            v-for="link in navLinks"
            :key="link.to"
            :to="link.to"
            @click="closeMobileMenu"
            class="py-3 text-base font-medium no-underline transition-colors duration-200"
            :class="isActive(link.to)
              ? 'text-[#C3A456]'
              : 'text-white/70 hover:text-white'"
          >
            {{ link.label }}
          </RouterLink>
        </div>

        <!-- Auth -->
        <div class="flex flex-col gap-3 pt-4 border-t border-white/10 mt-4">
          <template v-if="authStore.isLoggedIn">
            <RouterLink
              to="/account"
              @click="closeMobileMenu"
              class="flex items-center gap-2 text-white/70 no-underline hover:text-white transition-colors duration-200"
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
              class="px-4 py-2 text-base font-medium text-white border border-white/20 rounded hover:bg-white/10 transition-colors duration-200"
              @click="showLogoutModal = true"
            >
              Uitloggen
            </button>
          </template>

          <template v-else>
            <RouterLink
              to="/login"
              @click="closeMobileMenu"
              class="text-white/70 hover:text-white no-underline transition-colors duration-200"
            >
              Inloggen
            </RouterLink>

            <RouterLink
              to="/register"
              @click="closeMobileMenu"
              class="px-4 py-2 text-center text-base font-medium bg-[#C3A456] text-[#15365F]
                     rounded no-underline hover:bg-[#d4b96a] transition-colors duration-200"
            >
              Registreren
            </RouterLink>
          </template>
        </div>
      </div>
    </transition>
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
