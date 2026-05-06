import api from './api'
import type { Municipality } from '@/types'

export const getAllMunicipalities = () =>
    api.get<Municipality[]>('/municipalities').then((r) => r.data)
