<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { onMounted, onUnmounted, ref, computed } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { logout } from '@/services/accountService'
import ModalComponent from '@/components/ModalComponent.vue'
import DropdownTransition from '@/components/DropdownTransition.vue'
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

function isGroupActive(paths: string[]) {
    return paths.some(p => isActive(p))
}

const openDropdown = ref<string | null>(null)

function toggleDropdown(name: string) {
    openDropdown.value = openDropdown.value === name ? null : name
}

function closeDropdowns() {
    openDropdown.value = null
}

const mobileMenuOpen = ref(false)

function closeMobileMenu() {
    mobileMenuOpen.value = false
}

onMounted(() => {
    window.addEventListener('click', closeDropdowns)
    onUnmounted(() => window.removeEventListener('click', closeDropdowns))
})

const navItems = [
    {
        type: 'dropdown' as const,
        label: 'Verkiezingen',
        key: 'verkiezingen',
        links: [
            { to: '/partylist',       label: 'Partijen',       icon: 'fa-chart-bar' },
            { to: '/zetelverdeling',  label: 'Zetelverdeling', icon: 'fa-landmark' },
            { to: '/map',             label: 'Kaart',          icon: 'fa-map' },
            { to: '/compare',         label: 'Vergelijken',    icon: 'fa-code-compare' },
            { to: '/peilingen',       label: 'Peilingen',      icon: 'fa-chart-line' },
        ],
    },
    {
        type: 'link' as const,
        to: '/nieuws',
        label: 'Nieuws',
    },
    {
        type: 'dropdown' as const,
        label: 'Parlement',
        key: 'parlement',
        links: [
            { to: '/debattenkalender', label: 'Debatten',       icon: 'fa-calendar-days' },
            { to: '/partijprogramma',  label: "Programma's",    icon: 'fa-file-lines' },
            { to: '/democratie',       label: 'Over democratie', icon: 'fa-building-columns' },
        ],
    },
    {
        type: 'link' as const,
        to: '/forums',
        label: 'Forums',
    },
]
</script>

<template>
    <header class="sticky top-0 z-50 bg-[var(--primary)] shadow-lg">
        <div class="px-4 md:px-6 flex items-center h-[68px] gap-3 border-b border-white/10">

            <button class="md:hidden w-10 h-10 flex items-center justify-center rounded-lg hover:bg-white/10 transition-colors"
                    @click="mobileMenuOpen = !mobileMenuOpen"
            >
                <div class="relative w-5 h-5">
                <span
                    class="absolute left-0 top-1 w-5 h-0.5 bg-white transition-all duration-300"
                    :class="mobileMenuOpen ? 'rotate-45 top-2.5' : ''"
                />
                    <span
                        class="absolute left-0 top-2.5 w-5 h-0.5 bg-white transition-all duration-300"
                        :class="mobileMenuOpen ? 'opacity-0' : ''"
                    />
                    <span
                        class="absolute left-0 top-4 w-5 h-0.5 bg-white transition-all duration-300"
                        :class="mobileMenuOpen ? '-rotate-45 top-2.5' : ''"
                    />
                </div>
            </button>

            <RouterLink
                to="/"
                class="flex items-center gap-2 text-white font-bold text-2xl tracking-wide no-underline hover:text-[var(--accent)] transition-colors duration-200 shrink-0"
            >
                <i class="fas fa-landmark text-[var(--accent)] text-lg shrink-0"></i>
                Democratie?
            </RouterLink>

            <nav class="hidden lg:flex items-center gap-2 ml-8">

                <template v-for="item in navItems" :key="item.label">

                    <div v-if="item.type === 'dropdown'" class="relative" @click.stop>
                        <button
                            class="relative flex items-center gap-1.5 px-4 h-11 text-base font-medium transition-colors duration-200 whitespace-nowrap rounded-md cursor-pointer"
                            :class="isGroupActive(item.links.map(l => l.to))
                ? 'text-[var(--accent)]'
                : 'text-white/70 hover:text-white hover:bg-white/10'"
                            @click="toggleDropdown(item.key)"
                        >
                            {{ item.label }}
                            <i class="fas fa-chevron-down text-[9px] transition-transform duration-200"
                               :class="openDropdown === item.key ? 'rotate-180' : ''" />
                            <span v-if="isGroupActive(item.links.map(l => l.to))"
                                  class="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--accent)] rounded-full" />
                        </button>

                        <DropdownTransition>
                            <div
                                v-if="openDropdown === item.key"
                                class="absolute top-full left-0 mt-1.5 bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl shadow-2xl overflow-hidden min-w-[190px] z-[200]"
                            >
                                <RouterLink
                                    v-for="link in item.links"
                                    :key="link.to"
                                    :to="link.to"
                                    class="flex items-center gap-3 px-4 py-3 text-base no-underline transition-colors"
                                    :class="isActive(link.to)
                    ? 'text-[var(--accent)] bg-[var(--accent)]/5 font-semibold'
                    : 'text-[var(--color-text)] hover:bg-[var(--color-background-soft)] font-normal'"
                                    @click="closeDropdowns"
                                >
                                    <i :class="`fas ${link.icon} text-xs w-4 text-center`"
                                       :style="isActive(link.to) ? 'color: var(--accent)' : 'color: var(--color-text-muted)'" />
                                    {{ link.label }}
                                </RouterLink>
                            </div>
                        </DropdownTransition>
                    </div>

                    <RouterLink
                        v-else
                        :to="item.to"
                        class="relative px-4 h-11 flex items-center text-base font-medium no-underline transition-colors duration-200 whitespace-nowrap rounded-md"
                        :class="isActive(item.to)
              ? 'text-[var(--accent)]'
              : 'text-white/70 hover:text-white hover:bg-white/10'"
                    >
                        {{ item.label }}
                        <span v-if="isActive(item.to)"
                              class="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--accent)] rounded-full" />
                    </RouterLink>

                </template>

                <RouterLink
                    to="/stemwijzer"
                    class="relative ml-2 px-4 h-11 flex items-center text-base font-semibold no-underline transition-colors duration-200 whitespace-nowrap rounded-md border"
                    :class="isActive('/stemwijzer')
            ? 'text-[var(--accent)] border-[var(--accent)]/60 bg-[var(--accent)]/10'
            : 'text-[var(--accent)]/80 border-[var(--accent)]/30 hover:text-[var(--accent)] hover:border-[var(--accent)]/60 hover:bg-[var(--accent)]/10'"
                >
                    <i class="fas fa-scale-balanced text-xs mr-1.5" />
                    Stemwijzer
                </RouterLink>

            </nav>

            <div class="flex-1" />

            <form @submit.prevent="submitSearch" class="hidden md:block w-44 focus-within:w-64 transition-[width] duration-300 ease-in-out shrink-0">
                <div class="relative">
                    <i class="fas fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-white/30 text-xs pointer-events-none" />
                    <input
                        ref="searchInputRef"
                        v-model="searchQuery"
                        type="search"
                        placeholder="Zoeken… (druk /)"
                        class="w-full pl-9 pr-3 py-2 rounded-lg bg-white/10 text-white placeholder:text-white/30 text-base outline-none focus:bg-white/20 focus:ring-1 focus:ring-[var(--accent)]/60 transition-colors border border-transparent focus:border-[var(--accent)]/40"
                    />
                </div>
            </form>

            <div class="flex items-center gap-2 shrink-0">
                <button
                    @click="toggleDark"
                    :title="isDark ? 'Lichtmodus' : 'Donkermodus'"
                    class="w-9 h-9 flex items-center justify-center rounded-lg text-white/60 hover:text-white hover:bg-white/10 transition-colors duration-200 cursor-pointer"
                >
                    <i :class="isDark ? 'fas fa-sun' : 'fas fa-moon'" class="text-base" />
                </button>
                <NotificationBellComponent v-if="authStore.isLoggedIn" />

                <template v-if="authStore.isLoggedIn">
                    <RouterLink
                        to="/account"
                        class="flex items-center gap-2 text-white/70 text-base no-underline hover:text-white transition-colors duration-200 px-2 py-1.5 rounded-lg hover:bg-white/10"
                    >
            <span
                class="w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold shrink-0"
                :style="{ backgroundColor: avatarColor, color: avatarTextColor }"
            >
              {{ authStore.account?.name?.charAt(0).toUpperCase() }}
            </span>
                        <span class="hidden 2xl:inline">{{ authStore.account?.name }}</span>
                    </RouterLink>
                    <button
                        class="hidden xl:block px-3 py-1.5 text-sm font-medium text-white/70 border border-white/20 rounded-lg hover:bg-white/10 hover:text-white transition-colors duration-200 cursor-pointer"
                        @click="showLogoutModal = true"
                    >
                        Uitloggen
                    </button>
                </template>

                <template v-else>
                    <RouterLink
                        to="/login"
                        class="hidden xl:block px-3 py-1.5 text-sm font-medium no-underline transition-colors duration-200 rounded-lg hover:bg-white/10"
                        :class="isActive('/login') ? 'text-[var(--accent)]' : 'text-white/70 hover:text-white'"
                    >
                        Inloggen
                    </RouterLink>
                    <RouterLink
                        to="/register"
                        class="hidden xl:block px-3 py-1.5 text-sm font-medium bg-[var(--accent)] text-[var(--primary)] rounded-lg no-underline hover:bg-[#d4b96a] transition-colors duration-200 font-semibold"
                    >
                        Registreren
                    </RouterLink>
                </template>
            </div>

        </div>
        <DropdownTransition>
            <div
                v-if="mobileMenuOpen"
                class="lg:hidden border-b border-white/10 bg-[var(--primary)]"
            >
                <div class="p-4">
                    <form @submit.prevent="submitSearch">
                        <div class="relative">
                            <i
                                class="fas fa-magnifying-glass absolute left-3 top-1/2 -translate-y-1/2 text-white/30 text-xs"
                            />

                            <input
                                v-model="searchQuery"
                                type="search"
                                placeholder="Zoeken..."
                                class="w-full pl-8 pr-3 py-2 rounded-lg bg-white/10 text-white text-sm"
                            />
                        </div>
                    </form>
                </div>

                <div class="px-2 pb-2">

                    <template
                        v-for="item in navItems"
                        :key="item.label"
                    >

                        <template v-if="item.type === 'link'">

                            <RouterLink
                                :to="item.to"
                                @click="closeMobileMenu"
                                class="flex items-center px-4 py-3 rounded-lg text-white/80 hover:bg-white/10 no-underline"
                            >
                                {{ item.label }}
                            </RouterLink>

                        </template>

                        <template v-else>

                            <div
                                class="px-4 py-2 text-xs uppercase tracking-wide text-white/40 font-semibold"
                            >
                                {{ item.label }}
                            </div>

                            <RouterLink
                                v-for="link in item.links"
                                :key="link.to"
                                :to="link.to"
                                @click="closeMobileMenu"
                                class="flex items-center gap-3 px-4 py-3 rounded-lg text-white/80 hover:bg-white/10 no-underline"
                            >
                                <i :class="`fas ${link.icon}`" />
                                {{ link.label }}
                            </RouterLink>

                        </template>

                    </template>

                    <RouterLink
                        to="/stemwijzer"
                        @click="closeMobileMenu"
                        class="mt-2 flex items-center justify-center gap-2 px-4 py-3 rounded-lg bg-[var(--accent)]/10 text-[var(--accent)] border border-[var(--accent)]/30 no-underline"
                    >
                        <i class="fas fa-scale-balanced" />
                        Stemwijzer
                    </RouterLink>
                </div>

                <div
                    class="border-t border-white/10 p-4"
                >
                    <template v-if="authStore.isLoggedIn">

                        <RouterLink
                            to="/account"
                            @click="closeMobileMenu"
                            class="flex items-center gap-3 text-white no-underline mb-3"
                        >
          <span
              class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold"
              :style="{ backgroundColor: avatarColor, color: avatarTextColor }"
          >
            {{ authStore.account?.name?.charAt(0).toUpperCase() }}
          </span>

                            {{ authStore.account?.name }}
                        </RouterLink>

                        <button
                            class="w-full px-4 py-2 rounded-lg border border-white/10 text-left text-white/80 hover:bg-white/10"
                            @click="showLogoutModal = true"
                        >
                            Uitloggen
                        </button>

                    </template>

                    <template v-else>

                        <div class="flex flex-col gap-2">

                            <RouterLink
                                to="/login"
                                @click="closeMobileMenu"
                                class="px-4 py-2 rounded-lg text-center text-white/80 hover:bg-white/10 no-underline"
                            >
                                Inloggen
                            </RouterLink>

                            <RouterLink
                                to="/register"
                                @click="closeMobileMenu"
                                class="px-4 py-2 rounded-lg text-center bg-[var(--accent)] text-[var(--primary)] font-semibold no-underline"
                            >
                                Registreren
                            </RouterLink>

                        </div>

                    </template>
                </div>
            </div>
        </DropdownTransition>
    </header>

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
