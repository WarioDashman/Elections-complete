import api from './api'

export const getAllVotes = (electionId: string): Promise<Record<string, Record<string, number>>> =>
    api.get(`/elections/${electionId}/votes/votes`).then((r) => r.data)

export const getVotesByConstituency = (electionId: string, constituencyName: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/constituencies/${encodeURIComponent(constituencyName)}/votes`).then((r) => r.data)

export const getVotesByMunicipality = (electionId: string, municipalityName: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/municipalities/${encodeURIComponent(municipalityName)}/votes`).then((r) => r.data)

// candidateId (as string key) → votes
export const getCandidateVotesByConstituency = (electionId: string, constituencyName: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/constituencies/${encodeURIComponent(constituencyName)}/candidate-votes`).then((r) => r.data)

export const getCandidateVotesByMunicipality = (electionId: string, municipalityName: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/municipalities/${encodeURIComponent(municipalityName)}/candidate-votes`).then((r) => r.data)

export const getVotesByPollingStation = (electionId: string, pollingStationId: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/polling-stations/${pollingStationId}/votes`).then((r) => r.data)

export const getCandidateVotesByPollingStation = (electionId: string, pollingStationId: string): Promise<Record<string, number>> =>
    api.get(`/elections/${electionId}/votes/polling-stations/${pollingStationId}/candidate-votes`).then((r) => r.data)
