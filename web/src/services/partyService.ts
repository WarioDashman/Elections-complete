import api from './api'

export const getAllParties = (electionId: string) =>
    api.get<unknown[]>(`/parties/${electionId}`).then((r) => r.data)

export const getParty = (electionId: string, partyId: string) =>
    api.get<unknown>(`/parties/${electionId}/${partyId}`).then((r) => r.data)
