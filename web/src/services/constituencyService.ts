import api from './api'
import type { Constituency } from '@/types'

export const getAllConstituencies = () =>
    api.get<Constituency[]>('/constituencies').then((r) => r.data)
