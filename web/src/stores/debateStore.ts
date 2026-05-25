import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUpcomingDebates } from '@/services/debateService'
import { DEBATE_STORAGE_KEY } from '@/utils/constants'
import { useToastStore } from '@/stores/toastStore'
import type { Debate, SavedReminder } from '@/types'

export const useDebateStore = defineStore('debates', () => {
  const debates = ref<Debate[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)
  const reminders = ref<SavedReminder[]>(loadFromStorage())

  function loadFromStorage(): SavedReminder[] {
    try {
      return JSON.parse(localStorage.getItem(DEBATE_STORAGE_KEY) ?? '[]')
    } catch {
      return []
    }
  }

  function persistReminders() {
    localStorage.setItem(DEBATE_STORAGE_KEY, JSON.stringify(reminders.value))
  }

  /** Fetches debates from the API. No-ops if data is already loaded. */
  async function fetchDebates() {
    if (debates.value.length) return
    loading.value = true
    error.value = null
    try {
      debates.value = await getUpcomingDebates()
    } catch {
      error.value = 'Kon debattenkalender niet laden. Probeer het later opnieuw.'
    } finally {
      loading.value = false
    }
  }

  function isReminded(id: string): boolean {
    return reminders.value.some((r) => r.id === id)
  }

  function addReminder(debate: Debate) {
    if (isReminded(debate.id)) return
    reminders.value.push({
      id: debate.id,
      title: debate.title,
      date: debate.date,
      time: debate.time,
    })
    persistReminders()
    useToastStore().show('Herinnering ingesteld')
  }

  function removeReminder(id: string) {
    reminders.value = reminders.value.filter((r) => r.id !== id)
    persistReminders()
    useToastStore().show('Herinnering verwijderd', 'info')
  }

  const upcomingReminders = computed(() => {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    return reminders.value
      .filter((r) => new Date(r.date) >= today)
      .sort((a, b) => a.date.localeCompare(b.date))
  })

  return {
    debates,
    loading,
    error,
    reminders,
    upcomingReminders,
    fetchDebates,
    isReminded,
    addReminder,
    removeReminder,
  }
})
