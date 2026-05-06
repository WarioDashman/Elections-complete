import type { Party } from '@/types'
import api from './api'

export const getAllParties = (electionId: string): Promise<Party[]> =>
    api.get<Party[]>(`/parties/${electionId}`).then((r) => r.data)

export const getParty = (electionId: string, partyId: string): Promise<Party> =>
    api.get<Party>(`/parties/${electionId}/${partyId}`).then((r) => r.data)
