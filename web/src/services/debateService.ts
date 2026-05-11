import api from './api'
import type { Debate } from '@/types'

export async function getUpcomingDebates(): Promise<Debate[]> {
    const response = await api.get<Debate[]>('/debates')
    return response.data
}
