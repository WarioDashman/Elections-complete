import api from './api'
import type { Party } from '@/types'

export const getAllParties = (electionId: string) =>
    api.get<Party[]>(`/parties/${electionId}`).then((r) => r.data)

export const getParty = (electionId: string, partyId: string) =>
    api.get<Party>(`/parties/${electionId}/${partyId}`).then((r) => r.data)
