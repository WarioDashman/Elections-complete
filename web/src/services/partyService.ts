import { get } from './api'

export function getAllParties(electionId: string) {
    return get<unknown[]>(`/parties/${electionId}`)
}

export function getParty(electionId: string, partyId: string) {
    return get<unknown>(`/parties/${electionId}/${partyId}`)
}
