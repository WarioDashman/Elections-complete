import api from './api'

export async function getCandidatesByParty(electionId: string, partyId: string) {
  const response = await api.get(`/elections/${electionId}/parties/${partyId}/candidates`)
  return response.data
}
