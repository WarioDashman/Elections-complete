<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import ModalComponent from '@/components/ModalComponent.vue'
import { useRouter } from 'vue-router'
import { getUpcomingDebates } from '@/services/debateService'
import type { Debate, SavedReminder } from '@/types'

const TYPE_META: Record<string, { label: string; color: string; bg: string }> = {
  plenair:   { label: 'Plenair debat',        color: 'text-[#15365F]',  bg: 'bg-[#15365F]/10' },
  commissie: { label: 'Commissievergadering',  color: 'text-[#007B5F]',  bg: 'bg-[#007B5F]/10' },
  debat:     { label: 'Debat',                color: 'text-[#C3A456]',  bg: 'bg-[#C3A456]/15' },
  stemming:  { label: 'Stemming',             color: 'text-purple-700', bg: 'bg-purple-100' },
  vragenuur: { label: 'Vragenuur',            color: 'text-gray-600',   bg: 'bg-gray-100' },
}

const TYPE_FILTERS = ['Alle', 'plenair', 'commissie', 'debat', 'stemming', 'vragenuur']
const STORAGE_KEY = 'debate_reminders'

const authStore = useAuthStore()
const router = useRouter()

const debates = ref<Debate[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const activeFilter = ref('Alle')
const reminders = ref<SavedReminder[]>([])
const showLoginModal = ref(false)
const showReminderConfirm = ref(false)
const pendingDebate = ref<Debate | null>(null)

const today = new Date()
today.setHours(0, 0, 0, 0)

const filteredDebates = computed(() => {
  let list = debates.value
  if (activeFilter.value !== 'Alle') {
    list = list.filter((d) => d.type === activeFilter.value)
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

function formatDate(isoDate: string): string {
  return new Date(isoDate).toLocaleDateString('nl-NL', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
  })
}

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

function isReminded(id: string): boolean {
  return reminders.value.some((r) => r.id === id)
}

function loadReminders() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    reminders.value = saved ? JSON.parse(saved) : []
  } catch {
    reminders.value = []
  }
}

function saveReminders() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(reminders.value))
  window.dispatchEvent(new StorageEvent('storage', { key: STORAGE_KEY }))
}

function handleReminderClick(debate: Debate) {
  if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
  if (isReminded(debate.id)) {
    reminders.value = reminders.value.filter((r) => r.id !== debate.id)
    saveReminders()
  } else {
    pendingDebate.value = debate
    showReminderConfirm.value = true
  }
}

function confirmReminder() {
  if (pendingDebate.value) {
    reminders.value = [
      ...reminders.value,
      {
        id: pendingDebate.value.id,
        title: pendingDebate.value.title,
        date: pendingDebate.value.date,
        time: pendingDebate.value.time,
      },
    ]
    saveReminders()
  }
  showReminderConfirm.value = false
  pendingDebate.value = null
}

onMounted(async () => {
  loadReminders()
  loading.value = true
  error.value = null
  try {
    debates.value = await getUpcomingDebates()
  } catch {
    error.value = 'Kon debattenkalender niet laden. Probeer het later opnieuw.'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="bg-[#15365F] text-white px-6 py-10">
    <div class="max-w-6xl mx-auto flex items-start justify-between gap-6">
      <div>
        <h1 class="text-4xl font-bold m-0">Debattenkalender</h1>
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
  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex items-center gap-2 overflow-x-auto pb-0.5">
      <button
        v-for="f in TYPE_FILTERS"
        :key="f"
        @click="activeFilter = f"
        class="shrink-0 px-4 py-1.5 rounded-full text-xs font-semibold border transition-all"
        :class="activeFilter === f
          ? 'bg-[#15365F] text-white border-[#15365F]'
          : 'bg-white text-gray-500 border-gray-200 hover:border-gray-400'"
      >
        {{ f === 'Alle' ? 'Alle' : TYPE_META[f]?.label ?? f }}
      </button>
    </div>
  </div>

  <!-- Reminder badge -->
  <div v-if="reminders.length > 0 && authStore.isLoggedIn" class="max-w-6xl mx-auto px-6 mt-6">
    <div class="flex items-center gap-3 bg-[#15365F]/5 border border-[#15365F]/20 rounded-xl px-5 py-3">
      <i class="fas fa-bell text-[#15365F] text-sm" />
      <p class="text-sm text-[#15365F] font-medium">
        Je hebt {{ reminders.length }} herinnering{{ reminders.length === 1 ? '' : 'en' }} ingesteld.
      </p>
    </div>
  </div>

  <!-- Loading -->
  <div v-if="loading" class="flex items-center justify-center py-24 text-gray-400 text-sm">
    <i class="fas fa-spinner fa-spin mr-2" /> Debattenkalender laden…
  </div>

  <!-- Error -->
  <div v-else-if="error" class="max-w-6xl mx-auto px-6 mt-8 py-3 border-l-4 border-amber-400 bg-orange-50 text-red-800 rounded-r text-sm">
    {{ error }}
  </div>

  <!-- Empty -->
  <div v-else-if="Object.keys(groupedDebates).length === 0" class="flex items-center justify-center py-24 text-gray-400 text-sm">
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
          :class="isToday(date as string) ? 'bg-[#C3A456]' : 'bg-[#15365F]'"
        />
        <div class="w-px flex-1 bg-gray-200 mt-1" />
      </div>

      <!-- Day content -->
      <div class="flex-1 flex flex-col gap-3 pb-2">
        <!-- Date label -->
        <div class="-mt-0.5 mb-1">
          <div
            class="inline-block px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider"
            :class="isToday(date as string) ? 'bg-[#C3A456] text-[#15365F]' : 'bg-gray-100 text-gray-500'"
          >
            {{ isToday(date as string) ? 'Vandaag' : formatDate(date as string) }}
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
            <div class="w-2 h-2 rounded-full bg-[#C3A456] ring-2 ring-white" />
          </div>

          <!-- Card -->
          <div class="flex-1 bg-white rounded-2xl border border-gray-100 shadow-sm p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition-shadow">
            <!-- Time column -->
            <div class="shrink-0 flex flex-col items-center sm:items-start gap-0.5 sm:w-24">
              <span
                class="font-bold text-[#15365F] leading-tight"
                :class="timeLabel(debate) === 'Gehele dag' ? 'text-sm' : 'text-2xl'"
              >
                {{ timeLabel(debate) }}
              </span>
              <span
                v-if="debate.endTime && debate.time !== debate.endTime"
                class="text-xs text-gray-400"
              >
                t/m {{ debate.endTime }}
              </span>
            </div>

            <div class="w-px bg-gray-100 hidden sm:block" />

            <div class="flex-1 flex flex-col gap-3">
              <div class="flex items-start justify-between gap-3">
                <div class="flex flex-col gap-1 flex-1 min-w-0">
                  <span
                    class="text-xs font-semibold px-2 py-0.5 rounded-full w-fit"
                    :class="[TYPE_META[debate.type]?.color ?? 'text-gray-600', TYPE_META[debate.type]?.bg ?? 'bg-gray-100']"
                  >
                    {{ TYPE_META[debate.type]?.label ?? debate.type }}
                  </span>
                  <h3 class="text-base font-bold text-gray-800 leading-snug line-clamp-2">
                    {{ cleanTitle(debate.title) }}
                  </h3>
                </div>

                <button
                  @click="handleReminderClick(debate)"
                  class="shrink-0 flex items-center gap-2 px-3 py-1.5 rounded-lg border text-xs font-semibold transition-all"
                  :class="isReminded(debate.id)
                    ? 'bg-[#15365F] text-white border-[#15365F]'
                    : 'bg-white text-gray-500 border-gray-200 hover:border-[#15365F] hover:text-[#15365F]'"
                >
                  <i :class="isReminded(debate.id) ? 'fas fa-bell text-[#C3A456]' : 'far fa-bell'" />
                  {{ isReminded(debate.id) ? 'Herinnering actief' : 'Herinner mij' }}
                </button>
              </div>

              <div class="flex items-center gap-4 flex-wrap text-xs text-gray-400">
                <span v-if="debate.location" class="flex items-center gap-1.5">
                  <i class="fas fa-location-dot" /> {{ debate.location }}
                </span>
                <a
                  v-if="debate.tweedekamerUrl"
                  :href="debate.tweedekamerUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="flex items-center gap-1 text-[#15365F] hover:underline ml-auto"
                >
                  Bekijk op tweedekamer.nl <i class="fas fa-external-link-alt text-[10px]" />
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
