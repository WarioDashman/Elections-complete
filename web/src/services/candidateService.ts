import { get } from './api'

export function getCandidatesByParty(electionId: string, partyId: string) {
    return get<unknown[]>(`/elections/${electionId}/parties/${partyId}/candidates`)
}
