import type { Candidate } from '@/types'
import api from './api'

export const getAllCandidates = (electionId: string): Promise<Candidate[]> =>
    api.get<Candidate[]>(`/elections/${electionId}/candidates`).then((r) => r.data)

export const getCandidatesByParty = (electionId: string, partyId: string): Promise<Candidate[]> =>
    api.get<Candidate[]>(`/elections/${electionId}/parties/${partyId}/candidates`).then((r) => r.data)
