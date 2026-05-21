import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAllCandidates, getCandidatesByParty, getCandidateById } from '@/services/candidateService'
import type { Candidate, CandidateDetail } from '@/types'

export const useCandidateStore = defineStore('candidates', () => {
  const candidatesByElection = ref<Record<string, Candidate[]>>({})
  const candidatesByParty    = ref<Record<string, Candidate[]>>({})
  const detailsByKey         = ref<Record<string, CandidateDetail>>({})
  const loadingElection      = ref<Record<string, boolean>>({})
  const loadingParty         = ref<Record<string, boolean>>({})
  const loadingDetail        = ref<Record<string, boolean>>({})
  const searchQuery          = ref<string>('')

  async function fetchAllCandidates(electionId: string) {
    if (candidatesByElection.value[electionId]) return
    loadingElection.value[electionId] = true
    try {
      candidatesByElection.value[electionId] = await getAllCandidates(electionId)
    } catch {
      candidatesByElection.value[electionId] = []
    } finally {
      loadingElection.value[electionId] = false
    }
  }

  async function fetchCandidatesByParty(electionId: string, partyId: string) {
    const key = `${electionId}::${partyId}`
    if (candidatesByParty.value[key]) return
    loadingParty.value[key] = true
    try {
      candidatesByParty.value[key] = await getCandidatesByParty(electionId, partyId)
    } catch {
      candidatesByParty.value[key] = []
    } finally {
      loadingParty.value[key] = false
    }
  }

  function getCandidates(electionId: string): Candidate[] {
    return candidatesByElection.value[electionId] ?? []
  }

  function getPartyCandidates(electionId: string, partyId: string): Candidate[] {
    return candidatesByParty.value[`${electionId}::${partyId}`] ?? []
  }

  function isLoadingElection(electionId: string): boolean {
    return loadingElection.value[electionId] ?? false
  }

  function isLoadingParty(electionId: string, partyId: string): boolean {
    return loadingParty.value[`${electionId}::${partyId}`] ?? false
  }

  async function fetchCandidateDetail(electionId: string, candidateId: string): Promise<void> {
    const key = `${electionId}::${candidateId}`
    if (detailsByKey.value[key]) return
    loadingDetail.value[key] = true
    try {
      detailsByKey.value[key] = await getCandidateById(electionId, candidateId)
    } finally {
      loadingDetail.value[key] = false
    }
  }

  function getCandidateDetail(electionId: string, candidateId: string): CandidateDetail | null {
    return detailsByKey.value[`${electionId}::${candidateId}`] ?? null
  }

  function isLoadingDetail(electionId: string, candidateId: string): boolean {
    return loadingDetail.value[`${electionId}::${candidateId}`] ?? false
  }

  function setSearchQuery(query: string): void {
    searchQuery.value = query.toLowerCase().trim()
  }

  return {
    searchQuery,
    fetchAllCandidates,
    fetchCandidatesByParty,
    fetchCandidateDetail,
    getCandidates,
    getPartyCandidates,
    getCandidateDetail,
    isLoadingElection,
    isLoadingParty,
    isLoadingDetail,
    setSearchQuery,
  }
})
