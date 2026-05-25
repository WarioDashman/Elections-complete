<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useDebateStore } from '@/stores/debateStore'
import { useNotificationStore } from '@/stores/notificationStore'
import { useAuthStore } from '@/stores/authStore'
import { formatDateDayMonth } from '@/utils/formatters'

const debateStore = useDebateStore()
const notifStore = useNotificationStore()
const authStore = useAuthStore()
const router = useRouter()

const showDropdown = ref(false)
const activeTab = ref<'party' | 'debates'>('party')
const dropdownRef = ref<HTMLElement | null>(null)

const totalCount = computed(() =>
    debateStore.upcomingReminders.length + notifStore.unreadCount
)

function onClickOutside(e: MouseEvent) {
    if (dropdownRef.value && !dropdownRef.value.contains(e.target as Node)) {
        showDropdown.value = false
    }
}

async function openDropdown() {
    showDropdown.value = !showDropdown.value
    if (showDropdown.value && authStore.isLoggedIn) {
        await notifStore.fetchNotifications()
    }
}

onMounted(() => {
    document.addEventListener('mousedown', onClickOutside)
    if (authStore.isLoggedIn) notifStore.startPolling()
})
onUnmounted(() => {
    document.removeEventListener('mousedown', onClickOutside)
    notifStore.stopPolling()
})
</script>

<template>
  <div ref="dropdownRef" class="relative">
    <button
      @click="openDropdown"
      class="relative flex items-center justify-center w-9 h-9 rounded-full hover:bg-white/10 transition-colors text-white/70 hover:text-white"
      title="Meldingen"
    >
      <i class="fas fa-bell text-sm" />
      <span
        v-if="totalCount > 0"
        class="absolute -top-0.5 -right-0.5 min-w-[16px] h-4 px-1 bg-[var(--accent)] text-[var(--primary-text)] text-[10px] font-bold rounded-full flex items-center justify-center"
      >
        {{ totalCount > 99 ? '99+' : totalCount }}
      </span>
    </button>

    <Transition
      enter-active-class="transition duration-150 ease-out"
      enter-from-class="opacity-0 scale-95 -translate-y-1"
      enter-to-class="opacity-100 scale-100 translate-y-0"
      leave-active-class="transition duration-100 ease-in"
      leave-from-class="opacity-100 scale-100 translate-y-0"
      leave-to-class="opacity-0 scale-95 -translate-y-1"
    >
      <div
        v-if="showDropdown"
        class="absolute right-0 top-full mt-2 w-80 bg-[var(--surface-card)] rounded-2xl shadow-xl border border-[var(--color-border)] overflow-hidden z-50"
      >
        <!-- Tabs -->
        <div class="flex border-b border-[var(--color-border)]">
          <button
            @click="activeTab = 'party'"
            class="flex-1 px-3 py-2.5 text-xs font-semibold transition-colors flex items-center justify-center gap-1.5"
            :class="activeTab === 'party'
              ? 'text-[var(--primary-text)] border-b-2 border-[var(--primary-text)]'
              : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
          >
            <i class="fas fa-flag" />
            Partij-updates
            <span
              v-if="notifStore.unreadCount > 0"
              class="ml-0.5 px-1.5 py-0.5 bg-[var(--accent)] text-[var(--primary-text)] text-[10px] font-bold rounded-full"
            >
              {{ notifStore.unreadCount }}
            </span>
          </button>
          <button
            @click="activeTab = 'debates'"
            class="flex-1 px-3 py-2.5 text-xs font-semibold transition-colors flex items-center justify-center gap-1.5"
            :class="activeTab === 'debates'
              ? 'text-[var(--primary-text)] border-b-2 border-[var(--primary-text)]'
              : 'text-[var(--color-text-muted)] hover:text-[var(--color-text)]'"
          >
            <i class="fas fa-calendar" />
            Debatten
            <span
              v-if="debateStore.upcomingReminders.length > 0"
              class="ml-0.5 px-1.5 py-0.5 bg-[var(--accent-secondary-light)] text-[var(--accent-secondary)] text-[10px] font-bold rounded-full"
            >
              {{ debateStore.upcomingReminders.length }}
            </span>
          </button>
        </div>

        <!-- Party notifications tab -->
        <div v-if="activeTab === 'party'">
          <div v-if="notifStore.notifications.length === 0" class="px-4 py-6 text-center text-sm text-[var(--color-text-muted)]">
            <i class="fas fa-flag text-2xl mb-2 block text-[var(--color-text-muted)]" />
            Nog geen meldingen.
            <p class="text-xs text-[var(--color-text-muted)] mt-1">Je krijgt een melding zodra er een nieuw forumbericht over een gevolgde partij wordt geplaatst.</p>
          </div>

          <div v-else class="flex flex-col divide-y divide-[var(--color-border)] max-h-72 overflow-y-auto">
            <div
              v-for="n in notifStore.notifications"
              :key="n.id"
              class="px-4 py-3 flex items-start gap-3 transition-colors"
              :class="[
                n.read ? 'hover:bg-[var(--surface)]' : 'bg-[var(--primary-tint)] hover:bg-[var(--primary-tint)]',
                n.forumId ? 'cursor-pointer' : ''
              ]"
              @click="() => { if (n.forumId) { showDropdown = false; router.push(`/forums/${n.forumId}`) } }"
            >
              <div class="shrink-0 w-8 h-8 rounded-full bg-[var(--primary-tint)] flex items-center justify-center">
                <i class="fas fa-flag text-[var(--primary-text)] text-xs" />
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-xs font-semibold text-[var(--color-text)] truncate">{{ n.title }}</p>
                <p class="text-xs text-[var(--color-text-muted)] truncate mt-0.5">{{ n.body }}</p>
              </div>
              <div v-if="!n.read" class="shrink-0 w-2 h-2 rounded-full bg-[var(--accent)] mt-1.5" />
            </div>
          </div>

          <div v-if="notifStore.notifications.some(n => !n.read)" class="px-4 py-2.5 border-t border-[var(--color-border)] bg-[var(--surface)]">
            <button
              @click="notifStore.markRead()"
              class="w-full text-center text-xs font-semibold text-[var(--primary-text)] hover:underline"
            >
              Alles als gelezen markeren
            </button>
          </div>
        </div>

        <!-- Debate reminders tab -->
        <div v-if="activeTab === 'debates'">
          <div v-if="debateStore.upcomingReminders.length === 0" class="px-4 py-6 text-center text-sm text-[var(--color-text-muted)]">
            <i class="far fa-calendar text-2xl mb-2 block" />
            Geen herinneringen ingesteld.
            <button
              @click="showDropdown = false; router.push('/debattenkalender')"
              class="block mx-auto mt-2 text-[var(--primary-text)] font-medium hover:underline text-xs"
            >
              Bekijk de debattenkalender
            </button>
          </div>

          <div v-else class="flex flex-col divide-y divide-[var(--color-border)] max-h-72 overflow-y-auto">
            <div
              v-for="reminder in debateStore.upcomingReminders"
              :key="reminder.id"
              class="px-4 py-3 flex items-start gap-3 hover:bg-[var(--surface)] transition-colors"
            >
              <div class="shrink-0 flex flex-col items-center bg-[var(--primary-tint)] rounded-xl px-2 py-1.5 min-w-[48px]">
                <span class="text-xs font-bold text-[var(--primary-text)]">{{ formatDateDayMonth(reminder.date) }}</span>
                <span class="text-[10px] text-[var(--color-text-muted)]">{{ reminder.time ?? '' }}</span>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-sm font-medium text-[var(--color-heading)] truncate">{{ reminder.title }}</p>
                <button
                  @click="debateStore.removeReminder(reminder.id)"
                  class="text-xs text-[var(--color-danger-text)] hover:opacity-80 mt-0.5"
                >
                  Verwijder herinnering
                </button>
              </div>
              <i class="fas fa-bell text-[var(--accent)] text-xs shrink-0 mt-1" />
            </div>
          </div>

          <div class="px-4 py-2.5 border-t border-[var(--color-border)] bg-[var(--surface)]">
            <button
              @click="showDropdown = false; router.push('/debattenkalender')"
              class="w-full text-center text-xs font-semibold text-[var(--primary-text)] hover:underline"
            >
              Beheer herinneringen in de debattenkalender
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>
