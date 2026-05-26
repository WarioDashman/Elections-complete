import type { Constituency } from '@/types'
import api from './api'

export const getAllConstituencies = (): Promise<Constituency[]> =>
    api.get<Constituency[]>('/constituencies').then((r) => r.data)

export const getConstituenciesByElection = (electionId: string): Promise<Constituency[]> =>
    api.get<Constituency[]>(`/constituencies/election/${electionId}`).then((r) => r.data)
