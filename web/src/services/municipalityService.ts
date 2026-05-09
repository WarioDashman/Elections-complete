import type { Municipality } from '@/types'
import api from './api'

export const getAllMunicipalities = (): Promise<Municipality[]> =>
    api.get<Municipality[]>('/municipalities').then((r) => r.data)
