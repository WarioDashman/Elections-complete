<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { useDebateStore } from '@/stores/debateStore'
import ModalComponent from '@/components/ModalComponent.vue'
import { useRouter } from 'vue-router'
import type { Debate } from '@/types'
import { formatDateWeekday } from '@/utils/formatters'
import SkeletonDebateItemComponent from '@/components/skeletons/SkeletonDebateItemComponent.vue'
import { DEBATE_TYPE_META, DEBATE_TYPE_FILTERS } from '@/utils/constants'
import SearchInputComponent from '@/components/SearchInputComponent.vue'

const authStore = useAuthStore()
const debateStore = useDebateStore()
const router = useRouter()

const activeFilter = ref('Alle')
const searchQuery = ref('')
const showLoginModal = ref(false)
const showReminderConfirm = ref(false)
const pendingDebate = ref<Debate | null>(null)

const filteredDebates = computed(() => {
  let list = debateStore.debates
  if (activeFilter.value !== 'Alle') {
    list = list.filter((d) => d.type === activeFilter.value)
  }
  const q = searchQuery.value.trim().toLowerCase()
  if (q) {
    list = list.filter((d) => cleanTitle(d.title).toLowerCase().includes(q))
  }
  return list
})

const groupedDebates = computed(() => {
  const groups: Record<string, Debate[]> = {}
  for (const debate of filteredDebates.value) {
    if (!groups[debate.date]) groups[debate.date] = []
    groups[debate.date].push(debate)
  }
  return groups
})

function isToday(isoDate: string): boolean {
  return new Date(isoDate).toDateString() === new Date().toDateString()
}

function cleanTitle(title: string): string {
  return title.replace(/\[.*?\]/g, '').trim()
}

function timeLabel(debate: Debate): string {
  if (!debate.time) return 'Gehele dag'
  if (debate.endTime && debate.time === debate.endTime) return 'Gehele dag'
  return debate.time
}

function handleReminderClick(debate: Debate) {
  if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
  if (debateStore.isReminded(debate.id)) {
    debateStore.removeReminder(debate.id)
  } else {
    pendingDebate.value = debate
    showReminderConfirm.value = true
  }
}

function confirmReminder() {
  if (pendingDebate.value) debateStore.addReminder(pendingDebate.value)
  showReminderConfirm.value = false
  pendingDebate.value = null
}

onMounted(() => debateStore.fetchDebates())
</script>

<template>
  <div class="bg-[var(--primary)] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto flex items-start justify-between gap-6">
      <div>
        <h1 class="text-4xl font-bold m-0 flex items-center gap-3"><i class="fas fa-calendar-days text-[var(--accent)] text-lg"></i>Debattenkalender</h1>
        <p class="text-white/60 mt-2 text-base m-0">
          Volg aankomende debatten in de Tweede Kamer. Stel herinneringen in om niets te missen.
        </p>
      </div>
      <div class="text-right shrink-0 hidden sm:block">
        <p class="text-white/50 text-xs uppercase tracking-wider">Bron</p>
        <p class="text-white/80 text-sm font-medium">tweedekamer.nl</p>
      </div>
    </div>
  </div>

  <!-- Type filter bar -->
  <div class="sticky top-20 z-10 bg-[var(--surface-card)] border-b border-[var(--color-border)] shadow-sm py-3">
    <div class="max-w-6xl mx-auto px-6 flex items-center gap-3 flex-wrap sm:flex-nowrap">

      <!-- Search input -->
      <div class="shrink-0 w-full sm:w-56">
        <SearchInputComponent v-model="searchQuery" placeholder="Debat zoeken…" />
      </div>

      <!-- Divider -->
      <div class="hidden sm:block w-px h-5 bg-[var(--color-background-mute)] shrink-0" />

      <!-- Type pills -->
      <div class="flex items-center gap-2 overflow-x-auto pb-0.5 flex-1">
        <button
          v-for="f in DEBATE_TYPE_FILTERS"
          :key="f"
          @click="activeFilter = f"
          class="shrink-0 px-4 py-1.5 rounded-full text-xs font-semibold border transition-all"
          :class="activeFilter === f
            ? 'bg-[var(--primary)] text-white border-[var(--primary)]'
            : 'bg-[var(--surface-card)] text-[var(--color-text-muted)] border-[var(--color-border)] hover:border-[var(--color-border-hover)]'"
        >
          {{ f === 'Alle' ? 'Alle' : DEBATE_TYPE_META[f]?.label ?? f }}
        </button>
      </div>

    </div>
  </div>

  <!-- Reminder badge -->
  <div v-if="debateStore.reminders.length > 0 && authStore.isLoggedIn" class="max-w-6xl mx-auto px-6 mt-6">
    <div class="flex items-center gap-3 bg-[var(--primary)]/5 border border-[var(--primary)]/20 rounded-xl px-5 py-3">
      <i class="fas fa-bell text-[var(--primary-text)] text-sm" />
      <p class="text-sm text-[var(--primary-text)] font-medium">
        Je hebt {{ debateStore.reminders.length }} herinnering{{ debateStore.reminders.length === 1 ? '' : 'en' }} ingesteld.
      </p>
    </div>
  </div>

  <!-- Skeleton loading -->
  <div v-if="debateStore.loading" class="max-w-6xl mx-auto px-6 py-8">
    <div v-for="n in 3" :key="n" class="flex gap-5 mb-10">
      <div class="flex flex-col items-center shrink-0 pt-0.5">
        <div class="w-4 h-4 rounded-full bg-[var(--color-background-mute)] animate-pulse" />
        <div class="w-px flex-1 bg-[var(--color-border)] mt-1" />
      </div>
      <div class="flex-1 flex flex-col gap-3 pb-2">
        <div class="h-6 w-48 bg-[var(--color-background-mute)] rounded-full animate-pulse mb-1" />
        <SkeletonDebateItemComponent v-for="m in 2" :key="m" />
      </div>
    </div>
  </div>

  <!-- Error -->
  <div v-else-if="debateStore.error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-[var(--color-error-bg)] text-[var(--color-error-text)] rounded-r text-sm">
    {{ debateStore.error }}
  </div>

  <!-- Empty -->
  <div v-else-if="Object.keys(groupedDebates).length === 0" class="flex items-center justify-center py-24 text-[var(--color-text-muted)] text-sm">
    Geen aankomende debatten gevonden.
  </div>

  <!-- Debates grouped by date — timeline layout -->
  <div v-else class="max-w-6xl mx-auto px-6 py-8">
    <div
      v-for="(dayDebates, date) in groupedDebates"
      :key="date"
      class="flex gap-5 mb-10 last:mb-0"
    >
      <!-- Timeline spine: big date dot + vertical line -->
      <div class="flex flex-col items-center shrink-0 pt-0.5">
        <div
          class="w-4 h-4 rounded-full shrink-0"
          :class="isToday(date as string) ? 'bg-[var(--accent)]' : 'bg-[var(--primary-text)]'"
        />
        <div class="w-px flex-1 bg-[var(--color-border)] mt-1" />
      </div>

      <!-- Day content -->
      <div class="flex-1 flex flex-col gap-3 pb-2">
        <!-- Date label -->
        <div class="-mt-0.5 mb-1">
          <div
            class="inline-block px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider"
            :class="isToday(date as string) ? 'bg-[var(--accent)] text-[var(--primary)]' : 'bg-[var(--color-background-soft)] text-[var(--color-text-muted)]'"
          >
            {{ isToday(date as string) ? 'Vandaag' : formatDateWeekday(date as string) }}
          </div>
        </div>

        <!-- Each event with its own sub-dot -->
        <div
          v-for="debate in dayDebates"
          :key="debate.id"
          class="flex gap-3 items-start"
        >
          <!-- Event dot on the sub-spine -->
          <div class="flex flex-col items-center shrink-0 mt-5">
            <div class="w-2 h-2 rounded-full bg-[var(--accent)] ring-2 ring-[var(--surface-card)]" />
          </div>

          <!-- Card -->
          <div class="flex-1 min-w-0 bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition-shadow overflow-hidden">
            <!-- Time column -->
            <div class="shrink-0 flex flex-col items-center sm:items-start gap-0.5 sm:w-24">
              <span
                class="font-bold text-[var(--primary-text)] leading-tight"
                :class="timeLabel(debate) === 'Gehele dag' ? 'text-sm' : 'text-2xl'"
              >
                {{ timeLabel(debate) }}
              </span>
              <span
                v-if="debate.endTime && debate.time !== debate.endTime"
                class="text-xs text-[var(--color-text-muted)]"
              >
                t/m {{ debate.endTime }}
              </span>
            </div>

            <div class="w-px bg-[var(--color-background-soft)] hidden sm:block" />

            <div class="flex-1 flex flex-col gap-3">
              <div class="flex items-start justify-between gap-3">
                <div class="flex flex-col gap-1 flex-1 min-w-0">
                  <span
                    class="text-xs font-semibold px-2 py-0.5 rounded-full w-fit"
                    :class="[DEBATE_TYPE_META[debate.type]?.color ?? 'text-[var(--color-text)]', DEBATE_TYPE_META[debate.type]?.bg ?? 'bg-[var(--color-background-soft)]']"
                  >
                    {{ DEBATE_TYPE_META[debate.type]?.label ?? debate.type }}
                  </span>
                  <h3 class="text-base font-bold text-[var(--color-heading)] leading-snug line-clamp-2">
                    {{ cleanTitle(debate.title) }}
                  </h3>
                </div>

                <button
                  @click="handleReminderClick(debate)"
                  class="shrink-0 flex items-center gap-2 px-3 py-1.5 rounded-lg border text-xs font-semibold transition-all"
                  :class="debateStore.isReminded(debate.id)
                    ? 'bg-[var(--primary)] text-white border-[var(--primary)]'
                    : 'bg-[var(--surface-card)] text-[var(--color-text-muted)] border-[var(--color-border)] hover:border-[var(--primary-text)] hover:text-[var(--primary-text)]'"
                >
                  <i :class="debateStore.isReminded(debate.id) ? 'fas fa-bell text-[var(--accent)]' : 'far fa-bell'" />
                  {{ debateStore.isReminded(debate.id) ? 'Herinnering actief' : 'Herinner mij' }}
                </button>
              </div>

              <div class="flex items-center gap-4 flex-wrap text-xs text-[var(--color-text-muted)]">
                <span v-if="debate.location" class="flex items-center gap-1.5">
                  <i class="fas fa-location-dot" /> {{ debate.location }}
                </span>
                <a
                  v-if="debate.tweedekamerUrl"
                  :href="debate.tweedekamerUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="flex items-center gap-1 text-[var(--primary-text)] hover:underline ml-auto"
                >
                  Bekijk op tweedekamer.nl <i class="fas fa-arrow-up-right-from-square text-[10px]" />
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <ModalComponent
    v-if="showLoginModal"
    variant="info"
    title="Inloggen vereist"
    description="Je moet ingelogd zijn om herinneringen in te stellen voor debatten."
    confirm-text="Inloggen"
    cancel-text="Sluiten"
    @confirm="router.push('/login')"
    @cancel="showLoginModal = false"
  />

  <ModalComponent
    v-if="showReminderConfirm"
    title="Herinnering instellen"
    description="Je ontvangt een melding via de notificatiebel in de navigatiebalk wanneer dit debat bijna begint."
    confirm-text="Herinnering instellen"
    cancel-text="Annuleren"
    @confirm="confirmReminder"
    @cancel="showReminderConfirm = false; pendingDebate = null"
  />
</template>
