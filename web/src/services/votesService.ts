import api from './api'

export const getAllVotes = (electionId: string) =>
    api.get<unknown>(`/elections/${electionId}/votes/votes`).then((r) => r.data)

export const getVotesByConstituency = (electionId: string, constituencyId: string) =>
    api
        .get<unknown>(`/elections/${electionId}/votes/constituencies/${constituencyId}/votes`)
        .then((r) => r.data)
