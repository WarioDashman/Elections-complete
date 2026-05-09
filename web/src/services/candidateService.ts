import type { Candidate, CandidateDetail } from '@/types'
import api from './api'

export const getAllCandidates = (electionId: string): Promise<Candidate[]> =>
    api.get<Candidate[]>(`/elections/${electionId}/candidates`).then((r) => r.data)

export const getCandidatesByParty = (electionId: string, partyId: string): Promise<Candidate[]> =>
    api.get<Candidate[]>(`/elections/${electionId}/parties/${partyId}/candidates`).then((r) => r.data)

export const getCandidateById = (electionId: string, candidateId: string | number): Promise<CandidateDetail> =>
    api.get<CandidateDetail>(`/elections/${electionId}/candidates/${candidateId}`).then((r) => r.data)
