<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const STORAGE_KEY = 'debate_reminders'

const router = useRouter()
const reminders = ref<string[]>([])
const showDropdown = ref(false)
const dropdownRef = ref<HTMLElement | null>(null)

const DEBATE_TITLES: Record<string, { title: string; date: string; time: string }> = {
  'tk-2026-05-13-klimaat':   { title: 'Klimaat en energietransitie',          date: '2026-05-13', time: '10:15' },
  'tk-2026-05-14-wonen':     { title: 'Woningbouw en volkshuisvesting',        date: '2026-05-14', time: '14:00' },
  'tk-2026-05-19-migratie':  { title: 'Migratiebeleid 2026',                  date: '2026-05-19', time: '13:00' },
  'tk-2026-05-21-vragenuur': { title: 'Vragenuur',                            date: '2026-05-21', time: '14:00' },
  'tk-2026-05-26-zorg':      { title: 'Wachtlijsten GGZ en toegang tot zorg', date: '2026-05-26', time: '10:00' },
  'tk-2026-06-03-begroting': { title: 'Begrotingsdebat: Hoofdlijnen',         date: '2026-06-03', time: '10:00' },
  'tk-2026-06-10-onderwijs': { title: 'Lerarentekort en onderwijskwaliteit',  date: '2026-06-10', time: '13:00' },
  'tk-2026-06-17-stikstof':  { title: 'Stikstof en landelijk gebied',         date: '2026-06-17', time: '10:15' },
  'tk-2026-06-24-eu':        { title: 'EU-Raad debat: Europese Raad',         date: '2026-06-24', time: '10:00' },
  'tk-2026-07-01-veiligheid':{ title: 'Openbare orde en criminaliteit',       date: '2026-07-01', time: '14:00' },
}

const upcomingReminders = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return reminders.value
    .filter((id) => {
      const info = DEBATE_TITLES[id]
      return info && new Date(info.date) >= today
    })
    .map((id) => ({ id, ...DEBATE_TITLES[id] }))
    .sort((a, b) => a.date.localeCompare(b.date))
})

const count = computed(() => upcomingReminders.value.length)

function formatDate(iso: string): string {
  return new Date(iso).toLocaleDateString('nl-NL', { day: 'numeric', month: 'short' })
}

function removeReminder(id: string) {
  reminders.value = reminders.value.filter((r) => r !== id)
  localStorage.setItem(STORAGE_KEY, JSON.stringify(reminders.value))
}

function loadReminders() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    reminders.value = saved ? JSON.parse(saved) : []
  } catch { reminders.value = [] }
}

function onStorageChange(e: StorageEvent) {
  if (e.key === STORAGE_KEY) loadReminders()
}

function onClickOutside(e: MouseEvent) {
  if (dropdownRef.value && !dropdownRef.value.contains(e.target as Node)) {
    showDropdown.value = false
  }
}

onMounted(() => {
  loadReminders()
  window.addEventListener('storage', onStorageChange)
  document.addEventListener('mousedown', onClickOutside)
})
onUnmounted(() => {
  window.removeEventListener('storage', onStorageChange)
  document.removeEventListener('mousedown', onClickOutside)
})
</script>

<template>
  <div ref="dropdownRef" class="relative">
    <button
      @click="showDropdown = !showDropdown"
      class="relative flex items-center justify-center w-9 h-9 rounded-full hover:bg-white/10 transition-colors text-white/70 hover:text-white"
      :title="`${count} debat${count === 1 ? '' : 'en'} in agenda`"
    >
      <i class="fas fa-bell text-sm" />
      <span
        v-if="count > 0"
        class="absolute -top-0.5 -right-0.5 min-w-[16px] h-4 px-1 bg-[#C3A456] text-[#15365F] text-[10px] font-bold rounded-full flex items-center justify-center"
      >
        {{ count }}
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
        class="absolute right-0 top-full mt-2 w-80 bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden z-50"
      >
        <div class="px-4 py-3 border-b border-gray-100 flex items-center justify-between">
          <div class="flex items-center gap-2">
            <i class="fas fa-bell text-[#15365F] text-sm" />
            <span class="text-sm font-bold text-gray-800">Debat herinneringen</span>
          </div>
          <button @click="showDropdown = false; router.push('/debattenkalender')" class="text-xs text-[#15365F] font-medium hover:underline">
            Kalender →
          </button>
        </div>

        <div v-if="upcomingReminders.length === 0" class="px-4 py-6 text-center text-sm text-gray-400">
          <i class="far fa-bell text-2xl mb-2 block" />
          Geen herinneringen ingesteld.
          <button @click="showDropdown = false; router.push('/debattenkalender')" class="block mx-auto mt-2 text-[#15365F] font-medium hover:underline text-xs">
            Bekijk de debattenkalender
          </button>
        </div>

        <div v-else class="flex flex-col divide-y divide-gray-50 max-h-72 overflow-y-auto">
          <div v-for="reminder in upcomingReminders" :key="reminder.id" class="px-4 py-3 flex items-start gap-3 hover:bg-gray-50 transition-colors">
            <div class="shrink-0 flex flex-col items-center bg-[#15365F]/8 rounded-xl px-2 py-1.5 min-w-[48px]">
              <span class="text-xs font-bold text-[#15365F]">{{ formatDate(reminder.date) }}</span>
              <span class="text-[10px] text-gray-400">{{ reminder.time }}</span>
            </div>
            <div class="flex-1 min-w-0">
              <p class="text-sm font-medium text-gray-800 truncate">{{ reminder.title }}</p>
              <button @click="removeReminder(reminder.id)" class="text-xs text-red-400 hover:text-red-600 mt-0.5">
                Verwijder herinnering
              </button>
            </div>
            <i class="fas fa-bell text-[#C3A456] text-xs shrink-0 mt-1" />
          </div>
        </div>

        <div class="px-4 py-3 border-t border-gray-100 bg-gray-50">
          <button @click="showDropdown = false; router.push('/debattenkalender')" class="w-full text-center text-xs font-semibold text-[#15365F] hover:underline">
            Beheer herinneringen in de debattenkalender
          </button>
        </div>
      </div>
    </Transition>
  </div>
</template>
