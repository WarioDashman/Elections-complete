import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAllParties } from '@/services/partyService'
import type { Party } from '@/types'

export const usePartyStore = defineStore('parties', () => {
  const partiesByElection = ref<Record<string, Party[]>>({})
  const loadingByElection = ref<Record<string, boolean>>({})
  const errorByElection   = ref<Record<string, string | null>>({})

  async function fetchParties(electionId: string) {
    if (partiesByElection.value[electionId]) return
    loadingByElection.value[electionId] = true
    try {
      partiesByElection.value[electionId] = await getAllParties(electionId)
    } catch {
      errorByElection.value[electionId] = 'Kon partijen niet laden.'
    } finally {
      loadingByElection.value[electionId] = false
    }
  }

  function getParties(electionId: string): Party[] {
    return partiesByElection.value[electionId] ?? []
  }

  function findParty(electionId: string, partyId: string | number): Party | undefined {
    return partiesByElection.value[electionId]?.find((p) => String(p.id) === String(partyId))
  }

  function isLoading(electionId: string): boolean {
    return loadingByElection.value[electionId] ?? false
  }

  function getError(electionId: string): string | null {
    return errorByElection.value[electionId] ?? null
  }

  return { partiesByElection, fetchParties, getParties, findParty, isLoading, getError }
})
