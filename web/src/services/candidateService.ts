import type { Candidate } from '@/types'
import api from './api'

export const getCandidatesByParty = (electionId: string, partyId: string) =>
    api
        .get<Candidate[]>(`/elections/${electionId}/parties/${partyId}/candidates`)
        .then((r) => r.data)
