import api from './api'

export const getCandidatesByParty = (electionId: string, partyId: string) =>
    api
        .get<unknown[]>(`/elections/${electionId}/parties/${partyId}/candidates`)
        .then((r) => r.data)
