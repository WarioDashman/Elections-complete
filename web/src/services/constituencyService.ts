import type { Constituency } from '@/types'
import api from './api'

export const getAllConstituencies = (): Promise<Constituency[]> =>
    api.get<Constituency[]>('/constituencies').then((r) => r.data)
