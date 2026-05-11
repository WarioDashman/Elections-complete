<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import ModalComponent from '@/components/ModalComponent.vue'
import { useRouter } from 'vue-router'

interface Debate {
  id: string
  title: string
  description: string
  date: string
  time: string
  endTime: string
  location: string
  type: 'plenair' | 'commissie' | 'debat' | 'stemming' | 'vragenuur'
  parties: string[]
  topic: string
  tweedekamerUrl?: string
}

const DEBATES: Debate[] = [
  {
    id: 'tk-2026-05-13-klimaat',
    title: 'Plenair debat: Klimaat en energietransitie',
    description: 'Debat over de voortgang van de energietransitie, de warmtewet en de nieuwe klimaatwet.',
    date: '2026-05-13', time: '10:15', endTime: '13:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'plenair',
    parties: ['PVV', 'GL-PvdA', 'VVD', 'D66', 'PvdD', 'CDA', 'BBB'],
    topic: 'Klimaat & Energie',
    tweedekamerUrl: 'https://www.tweedekamer.nl',
  },
  {
    id: 'tk-2026-05-14-wonen',
    title: 'Commissievergadering: Woningbouw en volkshuisvesting',
    description: 'Commissie bespreekt de voortgang van het Nationale Woonakkoord en de aanpak van de woningcrisis.',
    date: '2026-05-14', time: '14:00', endTime: '17:00',
    location: 'Commissiezaal 1, Tweede Kamer',
    type: 'commissie',
    parties: ['NSC', 'VVD', 'GL-PvdA', 'CDA', 'D66'],
    topic: 'Wonen',
    tweedekamerUrl: 'https://www.tweedekamer.nl',
  },
  {
    id: 'tk-2026-05-19-migratie',
    title: 'Plenair debat: Migratiebeleid 2026',
    description: 'Debat over de nieuwe Vreemdelingenwet, de asielopvang en Europees migratiebeleid.',
    date: '2026-05-19', time: '13:00', endTime: '18:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'plenair',
    parties: ['PVV', 'NSC', 'VVD', 'GL-PvdA', 'D66', 'BBB', 'DENK', 'SP'],
    topic: 'Migratie',
  },
  {
    id: 'tk-2026-05-21-vragenuur',
    title: 'Vragenuur',
    description: 'Wekelijks vragenuur waarbij Kamerleden de minister-president en andere bewindspersonen vragen kunnen stellen.',
    date: '2026-05-21', time: '14:00', endTime: '15:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'vragenuur',
    parties: [],
    topic: 'Actueel',
  },
  {
    id: 'tk-2026-05-26-zorg',
    title: 'Debat: Wachtlijsten GGZ en toegang tot zorg',
    description: 'De Kamer debatteert over de recordwachtlijsten in de geestelijke gezondheidszorg en het capaciteitsplan.',
    date: '2026-05-26', time: '10:00', endTime: '13:30',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'debat',
    parties: ['GL-PvdA', 'NSC', 'D66', 'SP', 'CDA', 'VVD', 'CU'],
    topic: 'Gezondheidszorg',
  },
  {
    id: 'tk-2026-06-03-begroting',
    title: 'Begrotingsdebat: Hoofdlijnen Prinsjesdag',
    description: 'Algemene politieke beschouwingen naar aanleiding van de Miljoenennota en de Rijksbegroting.',
    date: '2026-06-03', time: '10:00', endTime: '22:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'plenair',
    parties: ['PVV', 'GL-PvdA', 'VVD', 'NSC', 'D66', 'BBB', 'CDA', 'SP', 'CU', 'PvdD', 'DENK', 'SGP', 'FvD', 'Volt', 'JA21'],
    topic: 'Financiën & Begroting',
  },
  {
    id: 'tk-2026-06-10-onderwijs',
    title: 'Commissievergadering: Lerarentekort en onderwijskwaliteit',
    description: 'Bespreking van de arbeidsmarktsituatie in het onderwijs en de uitvoering van het Onderwijsakkoord.',
    date: '2026-06-10', time: '13:00', endTime: '16:30',
    location: 'Commissiezaal 3, Tweede Kamer',
    type: 'commissie',
    parties: ['NSC', 'GL-PvdA', 'D66', 'CDA', 'VVD', 'SP'],
    topic: 'Onderwijs',
  },
  {
    id: 'tk-2026-06-17-stikstof',
    title: 'Debat: Stikstof en landelijk gebied',
    description: 'Plenair debat over de uitvoering van het stikstofbeleid en de toekomst van de Nederlandse landbouw.',
    date: '2026-06-17', time: '10:15', endTime: '17:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'plenair',
    parties: ['BBB', 'PVV', 'NSC', 'VVD', 'GL-PvdA', 'PvdD', 'CDA', 'SGP', 'FvD'],
    topic: 'Landbouw & Natuur',
  },
  {
    id: 'tk-2026-06-24-eu',
    title: 'EU-Raad debat: Europese Raad juni 2026',
    description: 'Debat over de agenda van de Europese Raad, inclusief de meerjarenbegroting en klimaatdoelen.',
    date: '2026-06-24', time: '10:00', endTime: '13:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'debat',
    parties: ['D66', 'Volt', 'GL-PvdA', 'VVD', 'NSC', 'FvD', 'PVV'],
    topic: 'Europa',
  },
  {
    id: 'tk-2026-07-01-veiligheid',
    title: 'Debat: Openbare orde en georganiseerde criminaliteit',
    description: 'Debat over de aanpak van drugscriminaliteit, ondermijning en de capaciteit van de politie.',
    date: '2026-07-01', time: '14:00', endTime: '18:00',
    location: 'Plenaire zaal, Tweede Kamer',
    type: 'debat',
    parties: ['PVV', 'VVD', 'NSC', 'CDA', 'GL-PvdA', 'D66', 'SP'],
    topic: 'Veiligheid & Justitie',
  },
]

const TYPE_META: Record<string, { label: string; color: string; bg: string }> = {
  plenair:   { label: 'Plenair debat',       color: 'text-[#15365F]',  bg: 'bg-[#15365F]/10' },
  commissie: { label: 'Commissievergadering', color: 'text-[#007B5F]',  bg: 'bg-[#007B5F]/10' },
  debat:     { label: 'Debat',               color: 'text-[#C3A456]',  bg: 'bg-[#C3A456]/15' },
  stemming:  { label: 'Stemming',            color: 'text-purple-700', bg: 'bg-purple-100' },
  vragenuur: { label: 'Vragenuur',           color: 'text-gray-600',   bg: 'bg-gray-100' },
}

const TOPICS = ['Alle', 'Klimaat & Energie', 'Wonen', 'Migratie', 'Actueel', 'Gezondheidszorg', 'Financiën & Begroting', 'Onderwijs', 'Landbouw & Natuur', 'Europa', 'Veiligheid & Justitie']
const STORAGE_KEY = 'debate_reminders'

const authStore = useAuthStore()
const router = useRouter()
const activeFilter = ref('Alle')
const reminders = ref<Set<string>>(new Set())
const showLoginModal = ref(false)
const showReminderConfirm = ref(false)
const pendingDebateId = ref<string | null>(null)

const today = new Date()
today.setHours(0, 0, 0, 0)

const upcomingDebates = computed(() => {
  let list = DEBATES.filter((d) => new Date(d.date) >= today)
  if (activeFilter.value !== 'Alle') {
    list = list.filter((d) => d.topic === activeFilter.value)
  }
  return list.sort((a, b) => a.date.localeCompare(b.date))
})

const groupedDebates = computed(() => {
  const groups: Record<string, Debate[]> = {}
  for (const debate of upcomingDebates.value) {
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

function isReminded(id: string): boolean {
  return reminders.value.has(id)
}

function loadReminders() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) reminders.value = new Set(JSON.parse(saved))
  } catch { /* non-critical */ }
}

function saveReminders() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify([...reminders.value]))
  window.dispatchEvent(new StorageEvent('storage', { key: STORAGE_KEY }))
}

function handleReminderClick(debateId: string) {
  if (!authStore.isLoggedIn) { showLoginModal.value = true; return }
  if (reminders.value.has(debateId)) {
    reminders.value = new Set([...reminders.value].filter((id) => id !== debateId))
    saveReminders()
  } else {
    pendingDebateId.value = debateId
    showReminderConfirm.value = true
  }
}

function confirmReminder() {
  if (pendingDebateId.value) {
    reminders.value = new Set([...reminders.value, pendingDebateId.value])
    saveReminders()
  }
  showReminderConfirm.value = false
  pendingDebateId.value = null
}

onMounted(() => { loadReminders() })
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

  <div class="sticky top-18 z-10 bg-white border-b border-gray-100 shadow-sm px-6 py-3">
    <div class="max-w-6xl mx-auto flex items-center gap-2 overflow-x-auto pb-0.5">
      <button
        v-for="topic in TOPICS"
        :key="topic"
        @click="activeFilter = topic"
        class="shrink-0 px-4 py-1.5 rounded-full text-xs font-semibold border transition-all"
        :class="activeFilter === topic
          ? 'bg-[#15365F] text-white border-[#15365F]'
          : 'bg-white text-gray-500 border-gray-200 hover:border-gray-400'"
      >
        {{ topic }}
      </button>
    </div>
  </div>

  <div v-if="reminders.size > 0 && authStore.isLoggedIn" class="max-w-6xl mx-auto px-6 mt-6">
    <div class="flex items-center gap-3 bg-[#15365F]/5 border border-[#15365F]/20 rounded-xl px-5 py-3">
      <i class="fas fa-bell text-[#15365F] text-sm" />
      <p class="text-sm text-[#15365F] font-medium">
        Je hebt {{ reminders.size }} herinnering{{ reminders.size === 1 ? '' : 'en' }} ingesteld.
      </p>
    </div>
  </div>

  <div v-if="Object.keys(groupedDebates).length === 0" class="flex items-center justify-center py-24 text-gray-400 text-sm">
    Geen aankomende debatten gevonden voor dit thema.
  </div>

  <div v-else class="max-w-6xl mx-auto px-6 py-8 flex flex-col gap-10">
    <div v-for="(debates, date) in groupedDebates" :key="date" class="flex flex-col gap-4">
      <div class="flex items-center gap-3">
        <div
          class="px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider"
          :class="isToday(date as string) ? 'bg-[#C3A456] text-[#15365F]' : 'bg-gray-100 text-gray-500'"
        >
          {{ isToday(date as string) ? 'Vandaag' : formatDate(date as string) }}
        </div>
        <div class="flex-1 h-px bg-gray-100" />
      </div>

      <div
        v-for="debate in debates"
        :key="debate.id"
        class="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 flex flex-col sm:flex-row gap-5 hover:shadow-md transition-shadow"
      >
        <div class="shrink-0 flex flex-col items-center sm:items-start gap-1 sm:w-20">
          <span class="text-2xl font-bold text-[#15365F]">{{ debate.time }}</span>
          <span class="text-xs text-gray-400">t/m {{ debate.endTime }}</span>
        </div>
        <div class="w-px bg-gray-100 hidden sm:block" />
        <div class="flex-1 flex flex-col gap-3">
          <div class="flex items-start justify-between gap-3 flex-wrap">
            <div class="flex flex-col gap-1">
              <div class="flex items-center gap-2 flex-wrap">
                <span class="text-xs font-semibold px-2 py-0.5 rounded-full" :class="[TYPE_META[debate.type].color, TYPE_META[debate.type].bg]">
                  {{ TYPE_META[debate.type].label }}
                </span>
                <span class="text-xs text-gray-400 border border-gray-200 px-2 py-0.5 rounded-full">{{ debate.topic }}</span>
              </div>
              <h3 class="text-base font-bold text-gray-800 leading-snug">{{ debate.title }}</h3>
            </div>
            <button
              @click="handleReminderClick(debate.id)"
              class="shrink-0 flex items-center gap-2 px-3 py-1.5 rounded-lg border text-xs font-semibold transition-all"
              :class="isReminded(debate.id)
                ? 'bg-[#15365F] text-white border-[#15365F]'
                : 'bg-white text-gray-500 border-gray-200 hover:border-[#15365F] hover:text-[#15365F]'"
            >
              <i :class="isReminded(debate.id) ? 'fas fa-bell text-[#C3A456]' : 'far fa-bell'" />
              {{ isReminded(debate.id) ? 'Herinnering actief' : 'Herinner mij' }}
            </button>
          </div>
          <p class="text-sm text-gray-600 leading-relaxed">{{ debate.description }}</p>
          <div class="flex items-center gap-4 flex-wrap text-xs text-gray-400">
            <span class="flex items-center gap-1.5"><i class="fas fa-location-dot" /> {{ debate.location }}</span>
            <span v-if="debate.parties.length" class="flex items-center gap-1.5"><i class="fas fa-users" /> {{ debate.parties.join(', ') }}</span>
            <a v-if="debate.tweedekamerUrl" :href="debate.tweedekamerUrl" target="_blank" rel="noopener noreferrer" class="flex items-center gap-1 text-[#15365F] hover:underline ml-auto">
              Bekijk op tweedekamer.nl <i class="fas fa-external-link-alt text-[10px]" />
            </a>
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
    @cancel="showReminderConfirm = false; pendingDebateId = null"
  />
</template>
