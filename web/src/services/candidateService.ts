import type { Candidate } from '@/types'
import api from './api'

export const getAllCandidates = (electionId: string) =>
    api
        .get<Candidate[]>(`/elections/${electionId}/candidates`)
        .then((r) => r.data)

export const getCandidatesByParty = (electionId: string, partyId: string) =>
    api
        .get<Candidate[]>(`/elections/${electionId}/parties/${partyId}/candidates`)
        .then((r) => r.data)
