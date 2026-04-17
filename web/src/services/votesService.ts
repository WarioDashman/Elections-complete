import { get } from './api'

export function getAllVotes(electionId: string) {
    return get<unknown>(`/elections/${electionId}/votes/votes`)
}

export function getVotesByConstituency(electionId: string, constituencyId: string) {
    return get<unknown>(`/elections/${electionId}/votes/constituencies/${constituencyId}/votes`)
}
