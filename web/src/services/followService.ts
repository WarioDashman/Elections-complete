import api from './api'

export const followParty = (electionId: string, partyId: number) =>
    api.post(`/parties/${electionId}/${partyId}/follow`)

export const unfollowParty = (electionId: string, partyId: number) =>
    api.delete(`/parties/${electionId}/${partyId}/follow`)

export const isFollowingParty = (electionId: string, partyId: number) =>
    api.get<boolean>(`/parties/${electionId}/${partyId}/follow`).then((r) => r.data)

export const getFollowedPartyIds = () =>
    api.get<number[]>('/accounts/me/following').then((r) => r.data)
