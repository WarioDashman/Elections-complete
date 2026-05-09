import type { Votes } from '@/types'
import api from './api'

export const getAllVotes = (electionId: string): Promise<Votes[]> =>
    api.get<Votes[]>(`/elections/${electionId}/votes/votes`).then((r) => r.data)

export const getVotesByConstituency = (electionId: string, constituencyId: string): Promise<Votes[]> =>
    api.get<Votes[]>(`/elections/${electionId}/votes/constituencies/${constituencyId}/votes`).then((r) => r.data)
